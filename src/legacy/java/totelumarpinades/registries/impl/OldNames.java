package totelumarpinades.registries.impl;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import java.util.HashMap;
import java.util.Map;

/** Names from 1.13 on for things that 1.12.2 called differently or kept as variants of one item. */
final class OldNames {
    private static final Map<String, String> OLD = new HashMap<>();
    private static final Map<String, String> MODERN = new HashMap<>();

    static {
        String[] woods = {"oak", "spruce", "birch", "jungle", "acacia", "dark_oak"};
        for (int i = 0; i < woods.length; i++) {
            item(woods[i] + "_planks", "planks", i);
            item(woods[i] + "_log", i < 4 ? "log" : "log2", i % 4);
        }
        item("coal", "coal", 0);
        item("charcoal", "coal", 1);
        item("lapis_lazuli", "dye", 4);
        item("bone_meal", "dye", 15);
        item("quartz_block", "quartz_block", 0);
        item("carved_pumpkin", "pumpkin", 0);
        item("jack_o_lantern", "lit_pumpkin", 0);
        item("bricks", "brick_block", 0);
    }

    private OldNames() {
    }

    private static void item(String modern, String old, int variant) {
        OLD.put("minecraft:" + modern, "minecraft:" + old + "/" + variant);
        MODERN.put("minecraft:" + old + "/" + variant, "minecraft:" + modern);
    }

    static ItemStack stack(String id, int count) {
        String[] old = OLD.getOrDefault(id, id + "/0").split("/");
        Item item = Item.REGISTRY.getObject(new ResourceLocation(old[0]));
        return item == null ? ItemStack.EMPTY : new ItemStack(item, count, Integer.parseInt(old[1]));
    }

    static String of(ItemStack stack) {
        String name = String.valueOf(stack.getItem().getRegistryName());
        return MODERN.getOrDefault(name + "/" + (stack.getHasSubtypes() || !stack.isItemStackDamageable() ? stack.getMetadata() : 0), name);
    }

    static ResourceLocation entity(String id) {
        return new ResourceLocation(id.equals("minecraft:iron_golem") ? "minecraft:villager_golem" : id);
    }

    static String entity(ResourceLocation old) {
        String id = String.valueOf(old);
        return id.equals("minecraft:villager_golem") ? "minecraft:iron_golem" : id;
    }

    static String particle(String id) {
        switch (id.substring(id.indexOf(':') + 1)) {
            case "large_smoke":
            case "campfire_cosy_smoke": return "largesmoke";
            case "poof": return "explode";
            case "explosion": return "largeexplode";
            case "happy_villager": return "happyVillager";
            case "angry_villager": return "angryVillager";
            case "electric_spark":
            case "firework": return "fireworksSpark";
            case "enchant": return "enchantmenttable";
            case "enchanted_hit": return "magicCrit";
            default: return id.substring(id.indexOf(':') + 1);
        }
    }
}