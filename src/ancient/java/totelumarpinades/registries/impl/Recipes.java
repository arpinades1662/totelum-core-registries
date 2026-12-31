//? if <1.12 {
package totelumarpinades.registries.impl;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.ModContainer;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;
import org.apache.logging.log4j.LogManager;

import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/** The recipes that 1.12 reads from assets/(mod)/recipes. Before, each mod had to write them in its code. */
final class Recipes {
    private static final String END = ".json";

    private Recipes() {
    }

    /** Those of all the mods. */
    static void load() {
        for (ModContainer mod : Loader.instance().getActiveModList()) {
            File from = mod.getSource();
            String place = "assets/" + mod.getModId() + "/recipes/";
            try {
                if (from == null || !from.exists()) continue;
                if (from.isDirectory()) folder(from.toPath().resolve(place));
                else jar(from, place);
            } catch (IOException | RuntimeException e) {
                LogManager.getLogger(mod.getModId()).warn("Cannot read the recipes of {}", from, e);
            }
        }
    }

    private static void folder(Path all) throws IOException {
        if (!Files.isDirectory(all)) return;
        List<Path> files;
        try (Stream<Path> s = Files.walk(all)) {
            files = s.filter(p -> p.toString().endsWith(END)).sorted().collect(Collectors.toList());
        }
        for (Path p : files) if (!p.getFileName().toString().startsWith("_")) add(p.toString(), Files.newInputStream(p));
    }

    private static void jar(File file, String place) throws IOException {
        if (!file.getName().endsWith(".jar") && !file.getName().endsWith(".zip")) return;
        try (ZipFile zip = new ZipFile(file)) {
            for (ZipEntry e : Collections.list(zip.entries())) {
                String name = e.getName();
                if (name.startsWith(place) && name.endsWith(END) && name.charAt(name.lastIndexOf('/') + 1) != '_') add(name, zip.getInputStream(e));
            }
        }
    }

    private static void add(String name, InputStream from) throws IOException {
        try (InputStreamReader in = new InputStreamReader(from, StandardCharsets.UTF_8)) {
            String missing = add(new JsonParser().parse(in).getAsJsonObject());
            if (missing != null) LogManager.getLogger("totelumregistries").info("Without the recipe {}: here there is no {}", name, missing);
        } catch (RuntimeException e) {
            LogManager.getLogger("totelumregistries").warn("Cannot read the recipe {}", name, e);
        }
    }

    /** Returns what this version does not have of what it needs, or null if the recipe is there. */
    private static String add(JsonObject recipe) {
        JsonObject made = recipe.getAsJsonObject("result");
        ItemStack result = stack(made, 0);
        if (result.isEmpty()) return made.get("item").getAsString();
        result.setCount(made.has("count") ? made.get("count").getAsInt() : 1);
        if (!recipe.has("pattern")) {
            ShapelessOreRecipe r = new ShapelessOreRecipe(result);
            for (JsonElement e : recipe.getAsJsonArray("ingredients")) {
                Object one = ingredient(e);
                if (one == null) return e.toString();
                r.getInput().add(one);
            }
            GameRegistry.addRecipe(r);
            return null;
        }
        JsonArray pattern = recipe.getAsJsonArray("pattern");
        List<Object> shape = new ArrayList<>();
        StringBuilder flat = new StringBuilder();
        for (JsonElement line : pattern) {
            shape.add(line.getAsString());
            flat.append(line.getAsString());
        }
        JsonObject key = recipe.getAsJsonObject("key");
        // It only takes one thing for each letter: it is given any, and then what it really takes.
        for (Map.Entry<String, JsonElement> e : key.entrySet()) {
            shape.add(e.getKey().charAt(0));
            shape.add(Items.STICK);
        }
        ShapedOreRecipe r = new ShapedOreRecipe(result, shape.toArray());
        Object[] input = r.getInput();
        for (int i = 0; i < input.length; i++) {
            String letter = flat.substring(i, i + 1);
            if (letter.equals(" ")) continue;
            input[i] = ingredient(key.get(letter));
            if (input[i] == null) return key.get(letter).toString();
        }
        GameRegistry.addRecipe(r);
        return null;
    }

    /** A thing, or a list with those that it may be. Null if there is none of them. */
    private static Object ingredient(JsonElement e) {
        if (!e.isJsonArray()) return option(e.getAsJsonObject());
        ArrayList<ItemStack> all = new ArrayList<>();
        for (JsonElement x : e.getAsJsonArray()) {
            Object o = option(x.getAsJsonObject());
            if (o instanceof ItemStack) all.add((ItemStack) o);
            else if (o != null) for (Object s : (List<?>) o) all.add((ItemStack) s);
        }
        return all.isEmpty() ? null : all;
    }

    private static Object option(JsonObject o) {
        if (o.has("ore")) return OreDictionary.getOres(o.get("ore").getAsString());
        ItemStack s = stack(o, o.has("data") || !stack(o, 0).getHasSubtypes() ? 0 : OreDictionary.WILDCARD_VALUE);
        return s.isEmpty() ? null : s;
    }

    private static ItemStack stack(JsonObject o, int usual) {
        Item item = (Item) Item.REGISTRY.getObject(new ResourceLocation(o.get("item").getAsString()));
        return item == null ? ItemStack.EMPTY : new ItemStack(item, 1, o.has("data") ? o.get("data").getAsInt() : usual);
    }
}
//?}
