//? if <1.9 {
package totelumarpinades.registries.impl.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import org.apache.logging.log4j.LogManager;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/** A model of the later versions, with what it takes from its parents. The game of this one does not know them, or not all that they say. */
final class JsonModel {
    /** With the names of 1.9. */
    static final String FIRST = "firstperson_righthand", THIRD = "thirdperson_righthand", HEAD = "head", GUI = "gui", GROUND = "ground", FIXED = "fixed";

    private static final Map<String, JsonModel> KNOWN = new HashMap<>();

    /** Made from the pictures, as thick as one of their points. */
    boolean flat;
    /** Drawn by code. */
    boolean special;
    boolean shaded = true;
    /** Null if it has no shape of its own. */
    JsonArray elements;
    final Map<String, String> textures = new LinkedHashMap<>();
    private final Map<String, float[]> display = new HashMap<>();

    private JsonModel() {
    }

    /** "mod:item/thing". Null if it is not there. */
    static JsonModel of(String id) {
        if (KNOWN.containsKey(id)) return KNOWN.get(id);
        JsonModel m = null;
        try {
            m = read(id, 0);
        } catch (FileNotFoundException e) {
            LogManager.getLogger("totelumregistries").warn("There is no model {}", id);
        } catch (IOException | RuntimeException e) {
            LogManager.getLogger("totelumregistries").warn("Cannot read the model {}", id, e);
        }
        KNOWN.put(id, m);
        return m;
    }

    /** That of an item of the mods. */
    static JsonModel of(Item item) {
        ResourceLocation id = item.getRegistryName();
        return of(id.getNamespace() + ":item/" + id.getPath());
    }

    /** Before reading them again. */
    static void forget() {
        KNOWN.clear();
    }

    private static JsonModel read(String id, int depth) throws IOException {
        ResourceLocation name = new ResourceLocation(id);
        String place = name.getPath();
        JsonModel m = new JsonModel();
        if (place.equals("builtin/generated") || place.equals("item/generated") || place.equals("item/handheld")) {
            m.flat = true;
            if (!place.startsWith("builtin")) usual(m.display, place.endsWith("handheld"));
            return m;
        }
        if (place.equals("builtin/entity")) {
            m.special = true;
            return m;
        }
        if (place.equals("block/block")) {
            block(m.display);
            return m;
        }
        /*? if <1.8 {*/String known = known(place);/*?}*/
        if (depth > 32) throw new IOException("It is among its own parents");
        JsonObject json;
        /*? if <1.8 {*/if (known != null) json = new JsonParser().parse(known).getAsJsonObject(); else/*?}*/
        try (InputStreamReader in = new InputStreamReader(Minecraft.getMinecraft().getResourceManager()
                .getResource(new ResourceLocation(name.getNamespace(), "models/" + place + ".json")).getInputStream(), StandardCharsets.UTF_8)) {
            json = new JsonParser().parse(in).getAsJsonObject();
        }
        // With a shape of its own, the game does not allow it to have a parent: the build keeps it apart.
        String parent = json.has("parent") ? "parent" : "totelum_parent";
        if (json.has(parent)) {
            JsonModel p = read(json.get(parent).getAsString(), depth + 1);
            m.flat = p.flat;
            m.special = p.special;
            m.shaded = p.shaded;
            m.elements = p.elements;
            m.textures.putAll(p.textures);
            m.display.putAll(p.display);
        }
        if (json.has("ambientocclusion")) m.shaded = json.get("ambientocclusion").getAsBoolean();
        if (json.has("elements")) m.elements = json.getAsJsonArray("elements");
        if (json.has("textures")) for (Map.Entry<String, JsonElement> t : json.getAsJsonObject("textures").entrySet()) m.textures.put(t.getKey(), t.getValue().getAsString());
        if (json.has("display")) for (Map.Entry<String, JsonElement> d : json.getAsJsonObject("display").entrySet()) {
            JsonObject o = d.getValue().getAsJsonObject();
            m.display.put(d.getKey(), place(three(o, "rotation", 0), three(o, "translation", 0), three(o, "scale", 1)));
        }
        return m;
    }

    //? if <1.8 {
    /** The usual ones of the game, which this one does not have. Null for the rest. */
    private static String known(String place) {
        switch (place) {
            case "block/cube":
                StringBuilder faces = new StringBuilder();
                for (String s : new String[]{"down", "up", "north", "south", "west", "east"}) {
                    faces.append(faces.length() == 0 ? "" : ",").append("'").append(s).append("':{'texture':'#").append(s).append("','cullface':'").append(s).append("'}");
                }
                return "{'parent':'block/block','elements':[{'from':[0,0,0],'to':[16,16,16],'faces':{" + faces + "}}]}";
            case "block/cube_all": return cube("all", "all", "all", "all");
            case "block/cube_column": return cube("end", "end", "side", "side");
            case "block/cube_bottom_top": return cube("bottom", "top", "side", "side");
            case "block/orientable": return cube("top", "top", "front", "side");
            case "block/cross":
                return "{'ambientocclusion':false,'textures':{'particle':'#cross'},'elements':[" + sheet(0.8f, 8, 15.2f, 8, "north", "south") + "," + sheet(8, 0.8f, 8, 15.2f, "west", "east") + "]}";
            default: return null;
        }
    }

    private static String cube(String down, String up, String north, String side) {
        return "{'parent':'block/cube','textures':{'particle':'#" + side + "','down':'#" + down + "','up':'#" + up + "','north':'#" + north
                + "','south':'#" + side + "','west':'#" + side + "','east':'#" + side + "'}}";
    }

    private static String sheet(float x, float z, float toX, float toZ, String one, String other) {
        String face = "':{'uv':[0,0,16,16],'texture':'#cross'}";
        return "{'from':[" + x + ",0," + z + "],'to':[" + toX + ",16," + toZ + "],'shade':false,'rotation':{'origin':[8,8,8],'axis':'y','angle':45,'rescale':true},'faces':{'"
                + one + face + ",'" + other + face + "}}";
    }
    //?}

    /** What "#side" ends up being: "mod:block/thing". Null if nobody says it. */
    String texture(String name) {
        for (int i = 0; i < 32 && name != null; i++) {
            if (!name.startsWith("#")) return name;
            name = textures.get(name.substring(1));
        }
        return null;
    }

    /** Whether it says how it has to be held in the way of 1.9. */
    boolean stands() {
        return !display.isEmpty();
    }

    /** Where it goes when seen from there, by columns. */
    float[] stand(String from) {
        float[] m = display.get(from);
        return m == null ? Mats.one() : m.clone();
    }

    private static float[] three(JsonObject o, String name, float without) {
        if (!o.has(name)) return new float[]{without, without, without};
        JsonArray a = o.getAsJsonArray(name);
        return new float[]{a.get(0).getAsFloat(), a.get(1).getAsFloat(), a.get(2).getAsFloat()};
    }

    private static float[] place(float[] turn, float[] move, float[] scale) {
        return Mats.times(Mats.move(limit(move[0] / 16, 5), limit(move[1] / 16, 5), limit(move[2] / 16, 5)), Mats.turn(turn[0], 1, 0, 0), Mats.turn(turn[1], 0, 1, 0),
                Mats.turn(turn[2], 0, 0, 1), Mats.scale(limit(scale[0], 4), limit(scale[1], 4), limit(scale[2], 4)));
    }

    private static float limit(float value, float most) {
        return Math.max(-most, Math.min(most, value));
    }

    private static void put(Map<String, float[]> to, String from, float rx, float ry, float rz, float x, float y, float z, float scale) {
        to.put(from, place(new float[]{rx, ry, rz}, new float[]{x, y, z}, new float[]{scale, scale, scale}));
    }

    /** How the later versions hold what is flat. */
    private static void usual(Map<String, float[]> to, boolean tool) {
        put(to, GROUND, 0, 0, 0, 0, 2, 0, 0.5f);
        put(to, HEAD, 0, 180, 0, 0, 13, 7, 1);
        put(to, FIXED, 0, 180, 0, 0, 0, 0, 1);
        if (tool) {
            put(to, THIRD, 0, -90, 55, 0, 4, 0.5f, 0.85f);
            put(to, FIRST, 0, -90, 25, 1.13f, 3.2f, 1.13f, 0.68f);
        } else {
            put(to, THIRD, 0, 0, 0, 0, 3, 1, 0.55f);
            put(to, FIRST, 0, -90, 25, 1.13f, 3.2f, 1.13f, 0.68f);
        }
    }

    /** And the blocks. */
    private static void block(Map<String, float[]> to) {
        put(to, GUI, 30, 225, 0, 0, 0, 0, 0.625f);
        put(to, GROUND, 0, 0, 0, 0, 3, 0, 0.25f);
        put(to, FIXED, 0, 0, 0, 0, 0, 0, 0.5f);
        put(to, THIRD, 75, 45, 0, 0, 2.5f, 0, 0.375f);
        put(to, FIRST, 0, 45, 0, 0, 0, 0, 0.4f);
    }
}
//?}
