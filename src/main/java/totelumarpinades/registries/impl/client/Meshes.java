package totelumarpinades.registries.impl.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.world.item.ItemStack;
import totelumarpinades.registries.api.Entry;
import totelumarpinades.registries.api.client.Brush;
import totelumarpinades.registries.api.client.ItemMesh;
import totelumarpinades.registries.impl.ItemImpl;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

//? if <1.21.4 {
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import totelumarpinades.registries.impl.Ids;
//?}

/** Items that draw themselves: from BlockEntityWithoutLevelRenderer up to 1.21.3 and as a special model from 1.21.4. */
public final class Meshes {
    static final int FULL_BRIGHT = 0xF000F0;

    private static final Map<Object, ItemMesh> BY_ITEM = new ConcurrentHashMap<>();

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

    static void vertex(PoseStack.Pose pose, VertexConsumer out, int light, int overlay, float x, float y, float z, float u, float v, float nx, float ny, float nz) {
        //? if >=1.21 {
        /*out.addVertex(pose, x, y, z).setColor(255, 255, 255, 255).setUv(u, v).setOverlay(overlay).setLight(light).setNormal(pose, nx, ny, nz);
        *///?} elif >=1.20.5 {
        /*out.vertex(pose, x, y, z).color(255, 255, 255, 255).uv(u, v).overlayCoords(overlay).uv2(light).normal(pose, nx, ny, nz).endVertex();
        *///?} else {
        out.vertex(pose.pose(), x, y, z).color(255, 255, 255, 255).uv(u, v).overlayCoords(overlay).uv2(light).normal(pose.normal(), nx, ny, nz).endVertex();
        //?}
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

    //? if <1.21.4 {
    /** Returns false if the item has no mesh. */
    public static boolean draw(ItemStack stack, String view, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        ItemMesh mesh = of(stack);
        if (mesh == null) return false;
        PoseStack.Pose at = pose.last();
        mesh.draw(new ItemImpl(stack), view(view), (texture, glowing, painter) -> {
            if (glowing) {
                painter.accept(glow(at, buffers.getBuffer(RenderType.text(Ids.of(texture)))));
                return;
            }
            VertexConsumer out = ItemRenderer.getFoilBuffer(buffers, RenderType.entityCutout(Ids.of(texture)), false, stack.hasFoil());
            painter.accept((x, y, z, u, v, nx, ny, nz) -> vertex(at, out, light, overlay, x, y, z, u, v, nx, ny, nz));
        });
        return true;
    }
    //?}
}