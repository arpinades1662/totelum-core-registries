package totelumarpinades.registries.impl.client;

//? if >=1.15 {
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
//?}
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import totelumarpinades.registries.api.Entry;
import totelumarpinades.registries.api.client.Brush;
import totelumarpinades.registries.api.client.ItemMesh;
import totelumarpinades.registries.impl.Ids;
import totelumarpinades.registries.impl.ItemImpl;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

//? if >=1.15 && <1.21.4 {
import net.minecraft.client.renderer.MultiBufferSource;
//?}

/** Items that draw themselves: from BlockEntityWithoutLevelRenderer up to 1.21.3 and as a special model from 1.21.4. */
public final class Meshes {
    static final int FULL_BRIGHT = 0xF000F0;

    private static final Map<Object, ItemMesh> BY_ITEM = new ConcurrentHashMap<>();
    /** Items with images that arrive later and get sharper. */
    private static final Set<Object> SMOOTH = ConcurrentHashMap.newKeySet();

    private Meshes() {
    }

    static void add(Entry<Object> item, ItemMesh mesh) {
        item.whenReady(i -> BY_ITEM.put(i, mesh));
    }

    /** Null if the item uses a normal model. */
    static ItemMesh of(ItemStack stack) {
        return BY_ITEM.get(stack.getItem());
    }

    /** From the name of the constant, which has not changed since 1.16. */
    static ItemMesh.View view(String name) {
        switch (name) {
            case "FIRST_PERSON_RIGHT_HAND": return ItemMesh.View.FIRST_PERSON_RIGHT;
            case "FIRST_PERSON_LEFT_HAND": return ItemMesh.View.FIRST_PERSON_LEFT;
            case "THIRD_PERSON_RIGHT_HAND": return ItemMesh.View.THIRD_PERSON_RIGHT;
            case "THIRD_PERSON_LEFT_HAND": return ItemMesh.View.THIRD_PERSON_LEFT;
            case "GUI": return ItemMesh.View.GUI;
            case "GROUND": return ItemMesh.View.GROUND;
            case "FIXED": return ItemMesh.View.FIXED;
            case "HEAD": return ItemMesh.View.HEAD;
            default: return ItemMesh.View.OTHER;
        }
    }

    //? if >=1.15 {
    /** Draws an item in its own space. */
    static void draw(ItemMesh mesh, ItemStack stack, ItemMesh.View where, boolean shiny, PoseStack pose, Sheets to, int light, int overlay) {
        boolean near = where.isFirstPerson() || where == ItemMesh.View.GUI;
        mesh.draw(new ItemImpl(stack), where, to.layers(stack, shiny, pose, light, overlay, near ? 0 : 1, false));
    }

    //?} else {
    /*// Returns false if the item has no mesh. It goes where OpenGL is.
    public static boolean draw(ItemStack stack) {
        ItemMesh mesh = of(stack);
        if (mesh == null) return false;
        ItemMesh.View where = view(place);
        mesh.draw(new ItemImpl(stack), where, new Sheets(stack, where.isFirstPerson() || where == ItemMesh.View.GUI ? 0 : 1, false));
        return true;
    }
    *///?}

    //? if <1.21.4 {
    /** Where the item that the game is drawing now is, for the versions that do not say it. */
    public static String place = "GROUND";
    //?}

    //? if >=1.15 && <1.21.4 {
    /** Returns false if the item has no mesh. */
    public static boolean draw(ItemStack stack, String view, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        ItemMesh mesh = of(stack);
        if (mesh == null) return false;
        draw(mesh, stack, view(view), stack.hasFoil(), pose, new Sheets(buffers), light, overlay);
        return true;
    }
    //?}

    /** JPG images are read by {@link SmoothTexture}: the game only knows PNG. */
    static ResourceLocation texture(ItemStack of, String id) {
        return id.endsWith(".jpg") ? soft(of, id) : Ids.of(id);
    }

    /** Fur and skin of high resolution, always with mipmaps. */
    static ResourceLocation smooth(ItemStack of, String id) {
        return id.startsWith("minecraft:") ? Ids.of(id) : soft(of, id);
    }

    private static ResourceLocation soft(ItemStack of, String id) {
        SMOOTH.add(of.getItem());
        return SmoothTexture.of(id);
    }

    /** It changes when the item looks different, which is when a better image of it arrives. */
    static int looks(ItemStack stack) {
        return SMOOTH.contains(stack.getItem()) ? SmoothTexture.changes() : 0;
    }

    //? if >=1.15 {
    /** Blocks to the camera. 0 in the inventory, where things are drawn many times bigger than in the world. */
    static float distance(PoseStack.Pose at, float unit) {
        float[] m = new float[16];
        Poses.read(at.pose(), m, 0);
        return Poses.size(m) > 4 * unit ? 0 : (float) Math.sqrt(m[12] * m[12] + m[13] * m[13] + m[14] * m[14]);
    }

    /** A corner that is already in its place. */
    static void corner(VertexConsumer out, float x, float y, float z, int argb, float u, float v, int overlay, int light, float nx, float ny, float nz) {
        //? if >=1.21 {
        /*out.addVertex(x, y, z, argb, u, v, overlay, light, nx, ny, nz);
        *///?} else {
        out.vertex(x, y, z, (argb >> 16 & 255) / 255f, (argb >> 8 & 255) / 255f, (argb & 255) / 255f, (argb >>> 24) / 255f, u, v, overlay, light, nx, ny, nz);
        //?}
    }

    /** The brush of everything that does not glow. */
    static Brush brush(PoseStack.Pose pose, VertexConsumer out, int light, int overlay) {
        return new Brush() {
            private int a = 255, r = 255, g = 255, b = 255;

            @Override
            public void color(int argb) {
                a = argb >>> 24;
                r = argb >> 16 & 255;
                g = argb >> 8 & 255;
                b = argb & 255;
            }

            @Override
            public void vertex(float x, float y, float z, float u, float v, float nx, float ny, float nz) {
                //? if >=1.21 {
                /*out.addVertex(pose, x, y, z).setColor(r, g, b, a).setUv(u, v).setOverlay(overlay).setLight(light).setNormal(pose, nx, ny, nz);
                *///?} elif >=1.20.5 {
                /*out.vertex(pose, x, y, z).color(r, g, b, a).uv(u, v).overlayCoords(overlay).uv2(light).normal(pose, nx, ny, nz).endVertex();
                *///?} else {
                out.vertex(pose.pose(), x, y, z).color(r, g, b, a).uv(u, v).overlayCoords(overlay).uv2(light).normal(pose.normal(), nx, ny, nz).endVertex();
                //?}
            }
        };
    }

    /**
     * For sights, lasers and flashes: drawn with the type of the maps and signs, the only one in every version with soft
     * transparency and no shading. It hides the back of the faces, so each one is drawn on both sides.
     */
    static Brush glow(PoseStack.Pose pose, VertexConsumer out) {
        float[] face = new float[20];
        int[] n = {0};
        return (x, y, z, u, v, nx, ny, nz) -> {
            int i = n[0] * 5;
            face[i] = x;
            face[i + 1] = y;
            face[i + 2] = z;
            face[i + 3] = u;
            face[i + 4] = v;
            if (++n[0] < 4) return;
            n[0] = 0;
            for (int k = 0; k < 4; k++) lit(pose, out, face, k * 5);
            for (int k = 3; k >= 0; k--) lit(pose, out, face, k * 5);
        };
    }

    private static void lit(PoseStack.Pose pose, VertexConsumer out, float[] f, int i) {
        //? if >=1.21 {
        /*out.addVertex(pose, f[i], f[i + 1], f[i + 2]).setColor(255, 255, 255, 255).setUv(f[i + 3], f[i + 4]).setLight(FULL_BRIGHT);
        *///?} elif >=1.20.5 {
        /*out.vertex(pose, f[i], f[i + 1], f[i + 2]).color(255, 255, 255, 255).uv(f[i + 3], f[i + 4]).uv2(FULL_BRIGHT).endVertex();
        *///?} else {
        out.vertex(pose.pose(), f[i], f[i + 1], f[i + 2]).color(255, 255, 255, 255).uv(f[i + 3], f[i + 4]).uv2(FULL_BRIGHT).endVertex();
        //?}
    }
    //?}
}
