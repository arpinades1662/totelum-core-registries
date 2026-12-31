//? if <1.8 {
package totelumarpinades.registries.impl.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.data.AnimationMetadataSection;
import net.minecraft.item.Item;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.fml.client.FMLClientHandler;
import net.minecraftforge.fml.client.registry.ISimpleBlockRenderingHandler;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import org.apache.logging.log4j.LogManager;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * Blocks with the files of the later versions: which model for each state, and its boxes. A block gets its look by giving
 * {@link #TYPE} as its render type, and by calling {@link #stitch} and {@link #icon} where the game asks it for its icons.
 * Those with more than one state say which one it is through {@link #add}.
 */
public final class Shapes implements ISimpleBlockRenderingHandler {
    /** In which state a block is. */
    @FunctionalInterface
    public interface State {
        /** Such as "facing" and "north". @param world null when it is only going to be broken in pieces or held */
        Map<String, String> at(IBlockAccess world, int x, int y, int z, int meta);
    }

    /** One of the entries of the file. */
    private static final class Part {
        /** Each one is a set of conditions, and it is enough with one. Empty for always. */
        final List<Map<String, String>> when = new ArrayList<>();
        final List<Look> looks = new ArrayList<>();
        int weight;

        boolean fits(Map<String, String> state) {
            if (when.isEmpty()) return true;
            for (Map<String, String> all : when) {
                boolean yes = true;
                for (Map.Entry<String, String> c : all.entrySet()) yes &= Arrays.asList(c.getValue().split("\\|")).contains(state.get(c.getKey()));
                if (yes) return true;
            }
            return false;
        }

        /** The same one always in the same place. */
        Look pick(int x, int y, int z) {
            if (looks.size() == 1) return looks.get(0);
            long seed = x * 3129871L ^ z * 116129781L ^ y;
            seed = seed * seed * 42317861L + seed * 11L;
            int left = (int) Math.abs((seed >> 16) % weight);
            for (Look l : looks) if ((left -= l.weight) < 0) return l;
            return looks.get(0);
        }
    }

    private static final class Look {
        List<Face> faces = Collections.emptyList();
        IIcon[] icons = {};
        IIcon crumbs;
        int weight = 1;
    }

    private static final Map<Block, State> STATES = new IdentityHashMap<>();
    private static final Map<Block, List<Part>> KNOWN = new IdentityHashMap<>();
    /** Of the files that say something for every state at once, only the parts that fit are drawn; of the others, the first one. */
    private static final Map<Block, Boolean> MANY = new IdentityHashMap<>();
    public static final int TYPE = RenderingRegistry.getNextAvailableRenderId();

    static {
        RenderingRegistry.registerBlockHandler(new Shapes());
    }

    private Shapes() {
    }

    public static void add(Block block, State state) {
        STATES.put(block, state);
    }

    /** When the game asks for the icons of the block. */
    public static void stitch(Block block, IIconRegister to) {
        ResourceLocation id = block.getRegistryName();
        List<Part> parts = new ArrayList<>();
        JsonModel.forget();
        try (InputStreamReader in = new InputStreamReader(Minecraft.getMinecraft().getResourceManager()
                .getResource(new ResourceLocation(id.getNamespace(), "blockstates/" + id.getPath() + ".json")).getInputStream(), StandardCharsets.UTF_8)) {
            JsonObject json = new JsonParser().parse(in).getAsJsonObject();
            MANY.put(block, json.has("multipart"));
            if (json.has("multipart")) for (JsonElement e : json.getAsJsonArray("multipart")) {
                Part p = part(e.getAsJsonObject().get("apply"), to);
                if (e.getAsJsonObject().has("when")) conditions(e.getAsJsonObject().getAsJsonObject("when"), p.when);
                parts.add(p);
            }
            else for (Map.Entry<String, JsonElement> v : json.getAsJsonObject("variants").entrySet()) {
                Part p = part(v.getValue(), to);
                Map<String, String> all = new java.util.HashMap<>();
                for (String s : v.getKey().split(",")) if (s.indexOf('=') > 0) all.put(s.substring(0, s.indexOf('=')), s.substring(s.indexOf('=') + 1));
                if (!all.isEmpty()) p.when.add(all);
                parts.add(p);
            }
        } catch (IOException | RuntimeException e) {
            LogManager.getLogger("totelumregistries").warn("Cannot read how the block {} looks", id, e);
        }
        KNOWN.put(block, parts);
    }

    private static void conditions(JsonObject when, List<Map<String, String>> to) {
        if (when.has("OR")) {
            for (JsonElement e : when.getAsJsonArray("OR")) conditions(e.getAsJsonObject(), to);
            return;
        }
        Map<String, String> all = new java.util.HashMap<>();
        for (Map.Entry<String, JsonElement> c : when.entrySet()) all.put(c.getKey(), c.getValue().getAsString());
        to.add(all);
    }

    private static Part part(JsonElement json, IIconRegister to) {
        Part p = new Part();
        JsonArray all = json.isJsonArray() ? json.getAsJsonArray() : new JsonArray();
        if (!json.isJsonArray()) all.add(json);
        for (JsonElement e : all) {
            JsonObject o = e.getAsJsonObject();
            Look l = new Look();
            if (o.has("weight")) l.weight = o.get("weight").getAsInt();
            JsonModel m = JsonModel.of(o.get("model").getAsString());
            if (m != null) {
                l.faces = Face.of(m, o.has("x") ? o.get("x").getAsInt() : 0, o.has("y") ? o.get("y").getAsInt() : 0);
                l.icons = new IIcon[l.faces.size()];
                for (int i = 0; i < l.icons.length; i++) l.icons[i] = sprite(to, l.faces.get(i).texture);
                String crumbs = m.texture("#particle");
                l.crumbs = crumbs == null ? l.icons.length > 0 ? l.icons[0] : null : sprite(to, crumbs);
            }
            p.weight += l.weight;
            p.looks.add(l);
        }
        return p;
    }

    private static List<Look> looks(Block block, IBlockAccess world, int x, int y, int z, int meta) {
        List<Part> parts = KNOWN.get(block);
        if (parts == null) return Collections.emptyList();
        State s = STATES.get(block);
        Map<String, String> state = s == null ? Collections.<String, String>emptyMap() : s.at(world, x, y, z, meta);
        List<Look> found = new ArrayList<>();
        for (Part p : parts) {
            if (!p.fits(state)) continue;
            found.add(p.pick(x, y, z));
            if (!MANY.get(block)) break;
        }
        return found;
    }

    /** What the game breaks it in, and what it takes for the side of it. */
    public static IIcon icon(Block block, int side, int meta) {
        IIcon any = null;
        for (Look l : looks(block, null, 0, 0, 0, meta)) {
            for (int i = 0; i < l.icons.length; i++) if (l.faces.get(i).side == side && l.faces.get(i).against == side) return l.icons[i];
            if (any == null) any = l.crumbs;
        }
        return any == null ? ((TextureMap) Minecraft.getMinecraft().getTextureManager().getTexture(TextureMap.LOCATION_BLOCKS_TEXTURE)).getAtlasSprite("missingno") : any;
    }

    /** What an item is broken in. Null if it has nothing of its own. */
    public static IIcon icon(Item item, IIconRegister to) {
        JsonModel.forget();
        JsonModel m = JsonModel.of(item);
        String id = m == null ? null : m.texture(m.flat ? "#layer0" : "#particle");
        return id == null ? null : sprite(to, id);
    }

    /** A picture of the later versions, which are not where this one looks for them. */
    static IIcon sprite(IIconRegister to, String id) {
        String name = new ResourceLocation(id).toString();
        if (!(to instanceof TextureMap)) return to.registerIcon(name);
        TextureMap map = (TextureMap) to;
        TextureAtlasSprite there = map.getTextureExtry(name);
        if (there == null) map.setTextureEntry(name, there = new Sprite(name));
        return there;
    }

    private static final class Sprite extends TextureAtlasSprite {
        Sprite(String name) {
            super(name);
        }

        @Override
        public boolean hasCustomLoader(IResourceManager all, ResourceLocation id) {
            return true;
        }

        /** False is what goes well. */
        @Override
        public boolean load(IResourceManager all, ResourceLocation id) {
            ResourceLocation file = new ResourceLocation(id.getNamespace(), "textures/" + id.getPath() + ".png");
            try {
                IResource r = all.getResource(file);
                BufferedImage image;
                try (java.io.InputStream in = r.getInputStream()) {
                    image = ImageIO.read(in);
                }
                loadSprite(new BufferedImage[]{image}, (AnimationMetadataSection) r.getMetadata("animation"), Minecraft.getMinecraft().gameSettings.anisotropicFiltering > 1);
                return false;
            } catch (IOException e) {
                FMLClientHandler.instance().trackMissingTexture(file);
            } catch (RuntimeException e) {
                FMLClientHandler.instance().trackBrokenTexture(file, e.getMessage());
            }
            return true;
        }

        /** The game expects to have been given room for all of them. */
        @Override
        @SuppressWarnings({"unchecked", "rawtypes"})
        public void generateMipmaps(int levels) {
            List frames = framesTextureData;
            for (int i = 0; i < frames.size(); i++) if (frames.get(i) != null) frames.set(i, Arrays.copyOf((int[][]) frames.get(i), levels + 1));
            super.generateMipmaps(levels);
        }
    }

    /** The items have their own way: see {@link Meshes}. */
    @Override
    public void renderInventoryBlock(Block block, int meta, int type, RenderBlocks game) {
        Tessellator t = Tessellator.INSTANCE;
        t.startDrawingQuads();
        for (Look l : looks(block, null, 0, 0, 0, meta)) for (int i = 0; i < l.icons.length; i++) {
            Face f = l.faces.get(i);
            t.setNormal(f.nx, f.ny, f.nz);
            put(t, f, game.hasOverrideBlockTexture() ? game.overrideBlockTexture : l.icons[i], -0.5, -0.5, -0.5);
        }
        t.draw();
    }

    @Override
    public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int type, RenderBlocks game) {
        Tessellator t = Tessellator.INSTANCE;
        boolean any = false;
        int here = -1;
        float[] own = null;
        for (Look l : looks(block, world, x, y, z, world.getBlockMetadata(x, y, z))) for (int i = 0; i < l.icons.length; i++) {
            Face f = l.faces.get(i);
            if (f.against >= 0 && !game.renderAllFaces) {
                int[] w = Face.way(f.against);
                if (!seen(world, x + w[0], y + w[1], z + w[2], block, f.against)) continue;
            }
            any = true;
            IIcon icon = game.hasOverrideBlockTexture() ? game.overrideBlockTexture : l.icons[i];
            float light = f.shaded ? Face.LIGHT[f.side] : 1;
            // What is on the very edge takes the light of the block next to it, and the rest that of its own.
            int[] w = Face.way(f.side);
            if (edge(f)) {
                Corner c = new Corner(world, x + w[0], y + w[1], z + w[2], f.side);
                for (int k = 0; k < 4; k++) {
                    c.at(f.at[k * 3], f.at[k * 3 + 1], f.at[k * 3 + 2]);
                    t.setBrightness(c.bright);
                    t.setColorOpaque_F(light * c.shade, light * c.shade, light * c.shade);
                    vertex(t, f, k, icon, x, y, z);
                }
            } else {
                if (here < 0) here = block.getMixedBrightnessForBlock(world, x, y, z);
                t.setBrightness(here);
                t.setColorOpaque_F(light, light, light);
                put(t, f, icon, x, y, z);
            }
        }
        return any;
    }

    /** The same blocks of glass side by side have nothing between them only if the game says so. */
    private static boolean seen(IBlockAccess world, int x, int y, int z, Block block, int side) {
        return block.shouldSideBeRendered(world, x, y, z, side);
    }

    private static boolean edge(Face f) {
        int axis = f.side < 2 ? 1 : f.side < 4 ? 2 : 0;
        float at = f.side % 2 == 0 ? 0 : 1;
        for (int k = 0; k < 4; k++) if (Math.abs(f.at[k * 3 + axis] - at) > 1e-3f) return false;
        return true;
    }

    /** The soft shadows of the corners, as the game makes them for its cubes. */
    private static final class Corner {
        private final int[] lights = new int[9];
        private final float[] dark = new float[9];
        private final int side;
        private final boolean soft;
        int bright;
        float shade = 1;

        Corner(IBlockAccess world, int x, int y, int z, int side) {
            this.side = side;
            soft = Minecraft.isAmbientOcclusionEnabled();
            boolean[] solid = new boolean[9];
            for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) {
                int i = (a + 1) * 3 + b + 1;
                if (!soft && i != 4) continue;
                int px = side < 4 ? x + a : x, py = side < 2 ? y : y + b, pz = side < 2 ? z + b : side < 4 ? z : z + a;
                Block at = world.getBlock(px, py, pz);
                lights[i] = at.getMixedBrightnessForBlock(world, px, py, pz);
                dark[i] = at.getAmbientOcclusionLightValue();
                solid[i] = dark[i] < 1;
            }
            // Behind two solid ones there is no light to be seen.
            for (int i = 0; i < 9; i += 2) {
                if (i == 4 || !soft) continue;
                int one = i / 3 * 3 + 1, other = 3 + i % 3;
                if (solid[one] && solid[other]) {
                    lights[i] = lights[one];
                    dark[i] = dark[one];
                }
            }
        }

        void at(float x, float y, float z) {
            if (!soft) {
                bright = lights[4];
                return;
            }
            float a = Math.max(0, Math.min(1, side < 4 ? x : z)), b = Math.max(0, Math.min(1, side < 2 ? z : y));
            float sky = 0, lamp = 0;
            shade = 0;
            for (int i = 0; i < 2; i++) for (int j = 0; j < 2; j++) {
                float part = (i == 0 ? 1 - a : a) * (j == 0 ? 1 - b : b);
                if (part == 0) continue;
                int from = i * 3 + j;
                for (int n : new int[]{from, from + 1, from + 3, from + 4}) {
                    // Inside what is solid there is no light: it counts as the one in the middle.
                    int l = lights[n] == 0 ? lights[4] : lights[n];
                    sky += part * (l >> 16 & 255) / 4;
                    lamp += part * (l & 255) / 4;
                    shade += part * dark[n] / 4;
                }
            }
            bright = (int) sky << 16 | (int) lamp;
        }
    }

    private static void put(Tessellator t, Face f, IIcon icon, double x, double y, double z) {
        for (int k = 0; k < 4; k++) vertex(t, f, k, icon, x, y, z);
    }

    private static void vertex(Tessellator t, Face f, int k, IIcon icon, double x, double y, double z) {
        t.addVertexWithUV(x + f.at[k * 3], y + f.at[k * 3 + 1], z + f.at[k * 3 + 2], icon.getInterpolatedU(f.uv[k * 2]), icon.getInterpolatedV(f.uv[k * 2 + 1]));
    }

    @Override
    public boolean shouldRender3DInInventory(int type) {
        return true;
    }

    @Override
    public int getRenderId() {
        return TYPE;
    }
}
//?}
