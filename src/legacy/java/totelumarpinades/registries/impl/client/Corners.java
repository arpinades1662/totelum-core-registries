package totelumarpinades.registries.impl.client;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

import java.nio.ByteBuffer;
import java.util.Arrays;

/**
 * Faces of four corners on their way to the screen. The buffers of the game check every number and have no format with
 * color, light and normal at once. One mesh at a time, and only from the thread that draws.
 */
final class Corners {
    /** Numbers of four bytes per corner: place, color, texture, light and normal. */
    private static final int SIZE = 8, BYTES = SIZE * 4;
    static final int FULL_BRIGHT = 0xF000F0;

    private static int[] data = new int[4096 * SIZE];
    private static ByteBuffer sent = BufferUtils.createByteBuffer(4096 * BYTES);
    private static int count;

    private Corners() {
    }

    static void begin() {
        count = 0;
    }

    /** @param light as the game packs it */
    static void add(float x, float y, float z, int argb, float u, float v, int light, float nx, float ny, float nz) {
        int i = count++ * SIZE;
        if (i == data.length) data = Arrays.copyOf(data, i * 2);
        data[i] = Float.floatToRawIntBits(x);
        data[i + 1] = Float.floatToRawIntBits(y);
        data[i + 2] = Float.floatToRawIntBits(z);
        data[i + 3] = argb & 0xFF00FF00 | argb >> 16 & 255 | (argb & 255) << 16;
        data[i + 4] = Float.floatToRawIntBits(u);
        data[i + 5] = Float.floatToRawIntBits(v);
        data[i + 6] = light;
        data[i + 7] = (int) (nx * 127) & 255 | ((int) (ny * 127) & 255) << 8 | ((int) (nz * 127) & 255) << 16;
    }

    /**
     * They stay until {@link #begin}, so they can be drawn again.
     *
     * @param colored with the color of each one, and not the current one
     * @param lit     with the light of each one, and not the current one
     */
    static void draw(boolean colored, boolean lit) {
        if (count == 0) return;
        if (sent.capacity() < count * BYTES) sent = BufferUtils.createByteBuffer(count * BYTES * 3 / 2);
        sent.clear();
        sent.asIntBuffer().put(data, 0, count * SIZE);
        GlStateManager.glVertexPointer(3, GL11.GL_FLOAT, BYTES, sent);
        GlStateManager.glEnableClientState(GL11.GL_VERTEX_ARRAY);
        if (colored) {
            sent.position(12);
            GlStateManager.glColorPointer(4, GL11.GL_UNSIGNED_BYTE, BYTES, sent);
            GlStateManager.glEnableClientState(GL11.GL_COLOR_ARRAY);
        }
        sent.position(16);
        GlStateManager.glTexCoordPointer(2, GL11.GL_FLOAT, BYTES, sent);
        GlStateManager.glEnableClientState(GL11.GL_TEXTURE_COORD_ARRAY);
        if (lit) {
            sent.position(24);
            OpenGlHelper.setClientActiveTexture(OpenGlHelper.lightmapTexUnit);
            GlStateManager.glTexCoordPointer(2, GL11.GL_SHORT, BYTES, sent);
            GlStateManager.glEnableClientState(GL11.GL_TEXTURE_COORD_ARRAY);
            OpenGlHelper.setClientActiveTexture(OpenGlHelper.defaultTexUnit);
        }
        sent.position(28);
        GlStateManager.glNormalPointer(GL11.GL_BYTE, BYTES, sent);
        GlStateManager.glEnableClientState(GL11.GL_NORMAL_ARRAY);

        GlStateManager.glDrawArrays(GL11.GL_QUADS, 0, count);

        GlStateManager.glDisableClientState(GL11.GL_NORMAL_ARRAY);
        // What has come from an array leaves the current value of OpenGL in the air.
        if (lit) {
            OpenGlHelper.setClientActiveTexture(OpenGlHelper.lightmapTexUnit);
            GlStateManager.glDisableClientState(GL11.GL_TEXTURE_COORD_ARRAY);
            OpenGlHelper.setClientActiveTexture(OpenGlHelper.defaultTexUnit);
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, OpenGlHelper.lastBrightnessX, OpenGlHelper.lastBrightnessY);
        }
        GlStateManager.glDisableClientState(GL11.GL_TEXTURE_COORD_ARRAY);
        if (colored) {
            GlStateManager.glDisableClientState(GL11.GL_COLOR_ARRAY);
            GlStateManager.resetColor();
            GlStateManager.color(1, 1, 1, 1);
        }
        GlStateManager.glDisableClientState(GL11.GL_VERTEX_ARRAY);
    }
}
