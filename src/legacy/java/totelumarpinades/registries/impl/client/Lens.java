package totelumarpinades.registries.impl.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import totelumarpinades.registries.internal.ShaderPacks;

import java.lang.reflect.Field;
import java.nio.FloatBuffer;

/** Where the player looks from, and with what light. 1.12.2 has no camera: it is in the matrices of OpenGL. */
final class Lens {
    /** With the options that the game comes with. */
    static final float USUAL_ZOOM = 1.43f;

    private static final FloatBuffer MATRIX = BufferUtils.createFloatBuffer(16);
    private static float zoom = USUAL_ZOOM;
    private static boolean known;
    /** Of the old shaders mod. OptiFine took it in, and may still have its names here. */
    private static final Field OLD_PACKS = oldPacks();

    private Lens() {
    }

    private static Field oldPacks() {
        try {
            return Class.forName("shadersmod.client.Shaders").getField("shaderPackLoaded");
        } catch (ReflectiveOperationException | LinkageError e) {
            return null;
        }
    }

    /** Whether a shader pack is drawing the world. */
    static boolean shaded() {
        try {
            return ShaderPacks.inUse() || OLD_PACKS != null && OLD_PACKS.getBoolean(null);
        } catch (IllegalAccessException e) {
            return false;
        }
    }

    /** Before each frame. */
    static void next() {
        known = false;
    }

    /** In the last frame that has been drawn, or the one that is being drawn. */
    static Vec3d at() {
        RenderManager m = /*? if >=1.8 {*/Minecraft.getMinecraft().getRenderManager()/*?} else {*//*RenderManager.instance*//*?}*/;
        return ActiveRenderInfo.getCameraPosition().add(m.viewerPosX, m.viewerPosY, m.viewerPosZ);
    }

    private static FloatBuffer read(int which) {
        MATRIX.clear();
        GlStateManager.getFloat(which, MATRIX);
        return MATRIX;
    }

    /** Yaw and pitch of the camera, in degrees, as the game counts them. Only while the world is being drawn. */
    static float[] angles() {
        FloatBuffer m = read(GL11.GL_MODELVIEW_MATRIX);
        double x = -m.get(2), y = -m.get(6), z = -m.get(10);
        return new float[]{(float) Math.toDegrees(Math.atan2(-x, z)), (float) Math.toDegrees(Math.asin(Math.max(-1, Math.min(1, -y))))};
    }

    /** 1 is a right angle from the bottom to the top of the screen, and more is closer. */
    static float zoom() {
        if (known) return zoom;
        FloatBuffer m = read(GL11.GL_PROJECTION_MATRIX);
        // The menus and the shadows of the sun of some shader packs have no perspective: there the last one is good enough.
        if (m.get(11) > -0.5f) return zoom;
        known = true;
        return zoom = Math.abs(m.get(5));
    }

    /** Blocks to the camera from where something is about to be drawn. 0 in the inventory, where things are drawn many times bigger than in the world. */
    static float distance(float unit) {
        FloatBuffer m = read(GL11.GL_MODELVIEW_MATRIX);
        float size = (float) Math.sqrt(m.get(0) * m.get(0) + m.get(1) * m.get(1) + m.get(2) * m.get(2));
        return size > 4 * unit ? 0 : (float) Math.sqrt(m.get(12) * m.get(12) + m.get(13) * m.get(13) + m.get(14) * m.get(14));
    }

    /** How much of the light of the sky is left: 1 by day, and 0.2 at night. */
    static float sky(float partial) {
        World w = Minecraft.getMinecraft().world;
        return w == null ? 1 : w.getSunBrightness(partial);
    }

    /** From 0, pitch dark, to 1. @param light both of a place, as the game packs them */
    static float bright(int light, float partial) {
        float day = (sky(partial) - 0.2f) / 0.8f;
        return Math.max((light >> 4 & 15) / 15f, (light >> 20 & 15) / 15f * Math.max(0, Math.min(1, day)));
    }

    /** That of the blocks and that of the sky, as the game packs them. */
    static int light(World world, BlockPos at) {
        return world.getCombinedLight(at, 0);
    }
}
