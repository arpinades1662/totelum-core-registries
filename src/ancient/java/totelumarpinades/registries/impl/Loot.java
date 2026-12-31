//? if <1.9 {
package totelumarpinades.registries.impl;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.util.ResourceLocation;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/** The loot tables of 1.9 for the creatures of the mods, with what a creature uses of them. */
final class Loot {
    private static final Map<String, JsonObject> TABLES = new HashMap<>();
    private static final JsonObject NONE = new JsonObject();

    private final ModCreature from;
    private final boolean byPlayer;
    private final int looting;
    private final Random random;

    private Loot(ModCreature from, boolean byPlayer, int looting) {
        this.from = from;
        this.byPlayer = byPlayer;
        this.looting = looting;
        random = from.getRNG();
    }

    static void drop(ModCreature from, String place, boolean byPlayer, int looting) {
        new Loot(from, byPlayer, looting).table(from.spec().modId(), place, 0);
    }

    private static synchronized JsonObject read(String mod, String place) {
        return TABLES.computeIfAbsent(mod + ":" + place, k -> {
            try (InputStream in = ModCreature.class.getResourceAsStream("/assets/" + mod + "/loot_tables/" + place + ".json")) {
                return in == null ? NONE : new JsonParser().parse(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            } catch (IOException | RuntimeException e) {
                org.apache.logging.log4j.LogManager.getLogger("totelumregistries").warn("Cannot read the loot table {}", k, e);
                return NONE;
            }
        });
    }

    private void table(String mod, String place, int depth) {
        if (depth > 8) return;
        for (JsonElement p : list(read(mod, place), "pools")) {
            JsonObject pool = p.getAsJsonObject();
            if (!allowed(pool)) continue;
            for (int rolls = (int) Math.round(number(pool.get("rolls"), 1)); rolls > 0; rolls--) roll(pool, depth);
        }
    }

    private void roll(JsonObject pool, int depth) {
        List<JsonObject> some = new ArrayList<>();
        int total = 0;
        for (JsonElement e : list(pool, "entries")) {
            JsonObject entry = e.getAsJsonObject();
            if (!allowed(entry)) continue;
            some.add(entry);
            total += weight(entry);
        }
        if (total <= 0) return;
        int at = random.nextInt(total);
        for (JsonObject entry : some) {
            at -= weight(entry);
            if (at >= 0) continue;
            String type = plain(entry, "type"), name = entry.has("name") ? entry.get("name").getAsString() : "";
            if (type.equals("loot_table")) {
                ResourceLocation other = new ResourceLocation(name);
                table(other.getNamespace(), other.getPath(), depth + 1);
            } else if (type.equals("item")) {
                give(pool, entry, name);
            }
            return;
        }
    }

    private static int weight(JsonObject entry) {
        return entry.has("weight") ? entry.get("weight").getAsInt() : 1;
    }

    private void give(JsonObject pool, JsonObject entry, String name) {
        Item item = (Item) Item.REGISTRY.getObject(new ResourceLocation(name));
        ItemStack stack = item == null ? OldNames.stack(name, 1) : new ItemStack(item);
        if (stack.isEmpty()) return;
        double count = 1;
        int damage = stack.getMetadata();
        for (JsonObject of : new JsonObject[]{entry, pool}) for (JsonElement f : list(of, "functions")) {
            JsonObject function = f.getAsJsonObject();
            if (!allowed(function)) continue;
            switch (plain(function, "function")) {
                case "set_count":
                    count = Math.round(number(function.get("count"), 1));
                    break;
                case "looting_enchant":
                    count += Math.round(looting * number(function.get("count"), 0));
                    if (function.has("limit") && function.get("limit").getAsInt() > 0) count = Math.min(count, function.get("limit").getAsInt());
                    break;
                case "set_data":
                    damage = (int) Math.round(number(function.get("data"), 0));
                    break;
                case "set_damage":
                    damage = (int) Math.floor((1 - number(function.get("damage"), 1)) * stack.getMaxDamage());
                    break;
                case "furnace_smelt":
                    ItemStack done = FurnaceRecipes.instance().getSmeltingResult(new ItemStack(stack.getItem(), 1, damage));
                    if (done.isEmpty()) break;
                    stack = done.copy();
                    damage = done.getMetadata();
                    break;
                default:
            }
        }
        for (int left = (int) count; left > 0; ) {
            int some = Math.min(left, stack.getMaxStackSize());
            from.entityDropItem(new ItemStack(stack.getItem(), some, damage), 0);
            left -= some;
        }
    }

    private boolean allowed(JsonObject of) {
        for (JsonElement c : list(of, "conditions")) {
            JsonObject condition = c.getAsJsonObject();
            switch (plain(condition, "condition")) {
                case "killed_by_player":
                    if (byPlayer == (condition.has("inverse") && condition.get("inverse").getAsBoolean())) return false;
                    break;
                case "random_chance":
                    if (random.nextFloat() >= condition.get("chance").getAsFloat()) return false;
                    break;
                case "random_chance_with_looting":
                    if (random.nextFloat() >= condition.get("chance").getAsFloat() + looting * condition.get("looting_multiplier").getAsFloat()) return false;
                    break;
                case "entity_properties":
                    JsonObject wanted = condition.has("properties") ? condition.getAsJsonObject("properties") : NONE;
                    for (Map.Entry<String, JsonElement> w : wanted.entrySet()) if (w.getKey().endsWith("on_fire") && w.getValue().getAsBoolean() != from.isBurning()) return false;
                    break;
                default:
            }
        }
        return true;
    }

    private static JsonArray list(JsonObject of, String name) {
        return of.has(name) ? of.getAsJsonArray(name) : new JsonArray();
    }

    private static String plain(JsonObject of, String name) {
        String s = of.has(name) ? of.get(name).getAsString() : "";
        return s.substring(s.indexOf(':') + 1);
    }

    /** One, or any between two. */
    private double number(JsonElement n, double without) {
        if (n == null) return without;
        if (n.isJsonPrimitive()) return n.getAsDouble();
        double min = n.getAsJsonObject().get("min").getAsDouble(), max = n.getAsJsonObject().get("max").getAsDouble();
        return min + random.nextDouble() * (max - min);
    }
}
//?}
