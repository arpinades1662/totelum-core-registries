//? if <1.8 {
package totelumarpinades.registries.impl.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.client.event.RenderItemInFrameEvent;
import org.apache.logging.log4j.LogManager;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import totelumarpinades.registries.api.Entry;
import totelumarpinades.registries.api.RegistryIds;
import totelumarpinades.registries.api.client.ItemMesh;
import totelumarpinades.registries.api.client.Pixels;
import totelumarpinades.registries.impl.ItemImpl;
import totelumarpinades.registries.impl.Registrar;

import java.io.IOException;
import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** All the items of the mods: this game only knows how to draw icons, and theirs have the models of the later versions. */
final class Meshes implements IItemRenderer {
    private static final Map<Item, ItemMesh> BY_ITEM = new ConcurrentHashMap<>();
    private static final Meshes RENDERER = new Meshes();
    private static final FloatBuffer MATRIX = BufferUtils.createFloatBuffer(16);
    /** By the name of the model: what goes with each picture. */
    private static final Map<Item, Map<String, List<Face>>> SHAPES = new HashMap<>();
    /** How many pictures there are in each file, one under the other. */
    private static final Map<String, Integer> FRAMES = new HashMap<>();

    private Meshes() {
    }

    static void add(Entry<Object> item, ItemMesh mesh) {
        item.whenReady(o -> BY_ITEM.put((Item) o, mesh));
    }

    /** When all of them are registered. */
    static void place() {
        for (Object o : Registrar.registered(RegistryIds.ITEM)) MinecraftForgeClient.registerItemRenderer((Item) o, RENDERER);
    }

    /** The files may be others. */
    static void forget() {
        JsonModel.forget();
        SHAPES.clear();
        FRAMES.clear();
    }

    @Override
    public boolean handleRenderType(ItemStack stack, ItemRenderType type) {
        return type != ItemRenderType.FIRST_PERSON_MAP && JsonModel.of(stack.getItem()) != null;
    }

    /** Everything but the inventory as a block: it is what leaves the simplest place to begin from. */
    @Override
    public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack stack, ItemRendererHelper helper) {
        return helper != ItemRendererHelper.INVENTORY_BLOCK;
    }

    @Override
    public void renderItem(ItemRenderType type, ItemStack stack, Object... data) {
        JsonModel m = JsonModel.of(stack.getItem());
        if (m == null) return;
        Object who = data.length > 1 ? data[1] : null;
        switch (type) {
            case INVENTORY:
                draw(m, stack, ItemMesh.View.GUI, Holds.screen(m));
                break;
            case ENTITY:
                draw(m, stack, ItemMesh.View.GROUND, Holds.ground(m, stack.getItem()));
                break;
            case EQUIPPED_FIRST_PERSON:
                draw(m, stack, ItemMesh.View.FIRST_PERSON_RIGHT, Holds.firstPerson(m));
                break;
            default:
                boolean head = who instanceof EntityLivingBase && ((EntityLivingBase) who).getEquipmentInSlot(4) == stack;
                draw(m, stack, head ? ItemMesh.View.HEAD : ItemMesh.View.THIRD_PERSON_RIGHT, head ? Holds.head(m) : Holds.thirdPerson(m, stack.getItem(), who));
        }
    }

    static void frame(RenderItemInFrameEvent e) {
        JsonModel m = e.item == null || MinecraftForgeClient.getItemRenderer(e.item, ItemRenderType.ENTITY) != RENDERER ? null : JsonModel.of(e.item.getItem());
        if (m == null) return;
        e.setCanceled(true);
        draw(m, e.item, ItemMesh.View.FIXED, Holds.frame(m, e.entityItemFrame));
    }

    private static void draw(JsonModel m, ItemStack stack, ItemMesh.View view, float[] matrix) {
        ItemMesh mesh = BY_ITEM.get(stack.getItem());
        boolean screen = view == ItemMesh.View.GUI, rescale = GL11.glIsEnabled(GL12.GL_RESCALE_NORMAL), alpha = GL11.glIsEnabled(GL11.GL_ALPHA_TEST);
        GlStateManager.pushMatrix();
        MATRIX.clear();
        MATRIX.put(matrix).flip();
        GlStateManager.multMatrix(MATRIX);
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.enableRescaleNormal();
        GlStateManager.enableAlpha();
        // The game has turned it off, as for its icons.
        if (screen && !m.flat) GlStateManager.enableLighting();
        Sheets to = new Sheets(stack.hasEffect(), screen || view.isFirstPerson() ? 0 : 1, false, false);
        if (mesh != null) mesh.draw(new ItemImpl(stack), view, to);
        else for (Map.Entry<String, List<Face>> part : SHAPES.computeIfAbsent(stack.getItem(), i -> shape(m)).entrySet()) {
            float v = 16f * frames(part.getKey());
            to.draw(file(part.getKey()), false, b -> {
                for (Face f : part.getValue()) for (int k = 0; k < 4; k++) {
                    b.vertex(f.at[k * 3], f.at[k * 3 + 1], f.at[k * 3 + 2], f.uv[k * 2] / 16, f.uv[k * 2 + 1] / v, f.nx, f.ny, f.nz);
                }
            });
        }
        if (screen) GlStateManager.disableLighting();
        if (!rescale) GlStateManager.disableRescaleNormal();
        if (!alpha) GlStateManager.disableAlpha();
        GlStateManager.popMatrix();
    }

    private static Map<String, List<Face>> shape(JsonModel m) {
        Map<String, List<Face>> all = new LinkedHashMap<>();
        if (m.elements != null) {
            for (Face f : Face.of(m, 0, 0)) all.computeIfAbsent(f.texture, t -> new ArrayList<>()).add(f);
        } else if (m.flat) for (int i = 0; ; i++) {
            String picture = m.texture("#layer" + i);
            if (picture == null) break;
            flat(picture, all.computeIfAbsent(picture, t -> new ArrayList<>()));
        }
        return all;
    }

    /** Front, back, and the edge of every point that has nothing beside it. */
    private static void flat(String picture, List<Face> to) {
        Pixels p = read(picture);
        if (p == null) return;
        float back = 7.5f / 16, front = 8.5f / 16;
        to.add(face(picture, 0, 16, 16, 0, 0, 1, front, 0, 0, front, 1, 0, front, 1, 1, front));
        to.add(face(picture, 16, 0, 16, 0, 1, 1, back, 1, 0, back, 0, 0, back, 0, 1, back));
        int w = p.width, h = Math.max(1, p.height / frames(picture));
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
            if (!solid(p, x, y, h)) continue;
            float left = x / (float) w, right = (x + 1f) / w, top = 1 - y / (float) h, bottom = 1 - (y + 1f) / h;
            // The middle of the point, so that its neighbor does not show.
            float u = (x + 0.5f) * 16 / w, v = (y + 0.5f) * 16 / h;
            if (!solid(p, x - 1, y, h)) to.add(face(picture, u, u, v, v, left, top, back, left, bottom, back, left, bottom, front, left, top, front));
            if (!solid(p, x + 1, y, h)) to.add(face(picture, u, u, v, v, right, top, front, right, bottom, front, right, bottom, back, right, top, back));
            if (!solid(p, x, y - 1, h)) to.add(face(picture, u, u, v, v, left, top, back, left, top, front, right, top, front, right, top, back));
            if (!solid(p, x, y + 1, h)) to.add(face(picture, u, u, v, v, left, bottom, front, left, bottom, back, right, bottom, back, right, bottom, front));
        }
    }

    /** From the first corner, above to the left, down and round. */
    private static Face face(String picture, float u0, float u1, float v1, float v0, float... at) {
        Face f = new Face(picture);
        System.arraycopy(at, 0, f.at, 0, 12);
        f.uv[0] = f.uv[2] = u0;
        f.uv[4] = f.uv[6] = u1;
        f.uv[1] = f.uv[7] = v0;
        f.uv[3] = f.uv[5] = v1;
        return f.straight();
    }

    private static boolean solid(Pixels p, int x, int y, int h) {
        return x >= 0 && y >= 0 && x < p.width && y < h && p.argb[y * p.width + x] >>> 24 > 25;
    }

    private static String file(String picture) {
        ResourceLocation id = new ResourceLocation(picture);
        return id.getNamespace() + ":textures/" + id.getPath() + ".png";
    }

    private static Pixels read(String picture) {
        try (java.io.InputStream in = Minecraft.getMinecraft().getResourceManager().getResource(new ResourceLocation(file(picture))).getInputStream()) {
            return Pixels.read(in);
        } catch (IOException | RuntimeException e) {
            LogManager.getLogger("totelumregistries").warn("Cannot read the picture {}", picture, e);
            return null;
        }
    }

    /** Of those that move, only the first one is seen. */
    private static int frames(String picture) {
        return FRAMES.computeIfAbsent(picture, t -> {
            Pixels p = read(t);
            return p == null ? 1 : Math.max(1, p.height / p.width);
        });
    }

    /** JPG images are read by {@link SmoothTexture}, with their smaller versions; the game reads the rest as they are. */
    static ResourceLocation texture(String id) {
        return id.endsWith(".jpg") ? SmoothTexture.of(id) : new ResourceLocation(id);
    }

    /** Fur and skin of high resolution, always with mipmaps. */
    static ResourceLocation smooth(String id) {
        return id.startsWith("minecraft:") ? new ResourceLocation(id) : SmoothTexture.of(id);
    }
}
//?}
