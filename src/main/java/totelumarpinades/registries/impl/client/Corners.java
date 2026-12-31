//? if <1.15 {
/*package totelumarpinades.registries.impl.client;

import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

import java.nio.ByteBuffer;
import java.util.Arrays;

// Faces of four corners on their way to the screen. The buffers of the game check every number and have no format with
// color, light and normal at once. One mesh at a time, and only from the thread that draws.
final class Corners {
    // Numbers of four bytes per corner: place, color, texture, light and normal.
    private static final int SIZE = 8, BYTES = SIZE * 4;

    private static final float[] NOW = new float[16];
    private static int[] data = new int[4096 * SIZE];
    private static ByteBuffer sent = BufferUtils.createByteBuffer(4096 * BYTES);
    private static int count;

    private Corners() {
    }

    static void begin() {
        count = 0;
    }

    // The light, as the game packs it.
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

    // With the color of each one or the current one, and with the light of each one or the current one.
    // They stay until begin, so they can be drawn again.
    static void draw(boolean colored, boolean lit) {
        if (count == 0) return;
        int light = lit ? light() : 0;
        if (sent.capacity() < count * BYTES) sent = BufferUtils.createByteBuffer(count * BYTES * 3 / 2);
        sent.clear();
        sent.asIntBuffer().put(data, 0, count * SIZE);
        GlStateManager.vertexPointer(3, GL11.GL_FLOAT, BYTES, sent);
        GlStateManager.enableClientState(GL11.GL_VERTEX_ARRAY);
        if (colored) {
            sent.position(12);
            GlStateManager.colorPointer(4, GL11.GL_UNSIGNED_BYTE, BYTES, sent);
            GlStateManager.enableClientState(GL11.GL_COLOR_ARRAY);
        }
        sent.position(16);
        GlStateManager.texCoordPointer(2, GL11.GL_FLOAT, BYTES, sent);
        GlStateManager.enableClientState(GL11.GL_TEXTURE_COORD_ARRAY);
        if (lit) {
            sent.position(24);
            GLX.glClientActiveTexture(GLX.GL_TEXTURE1);
            GlStateManager.texCoordPointer(2, GL11.GL_SHORT, BYTES, sent);
            GlStateManager.enableClientState(GL11.GL_TEXTURE_COORD_ARRAY);
            GLX.glClientActiveTexture(GLX.GL_TEXTURE0);
        }
        sent.position(28);
        GlStateManager.normalPointer(GL11.GL_BYTE, BYTES, sent);
        GlStateManager.enableClientState(GL11.GL_NORMAL_ARRAY);

        GlStateManager.drawArrays(GL11.GL_QUADS, 0, count);

        GlStateManager.disableClientState(GL11.GL_NORMAL_ARRAY);
        // What has come from an array leaves the current value of OpenGL in the air.
        if (lit) {
            GLX.glClientActiveTexture(GLX.GL_TEXTURE1);
            GlStateManager.disableClientState(GL11.GL_TEXTURE_COORD_ARRAY);
            GLX.glClientActiveTexture(GLX.GL_TEXTURE0);
            light(light);
        }
        GlStateManager.disableClientState(GL11.GL_TEXTURE_COORD_ARRAY);
        if (colored) {
            GlStateManager.disableClientState(GL11.GL_COLOR_ARRAY);
            white();
        }
        GlStateManager.disableClientState(GL11.GL_VERTEX_ARRAY);
    }

    // Whatever the game believes that the current color is.
    static void white() {
        GlStateManager.clearCurrentColor();
        GlStateManager.color4f(1, 1, 1, 1);
    }

    // The light that the game has set for what is being drawn, as it packs it.
    static int light() {
        GlStateManager.activeTexture(GLX.GL_TEXTURE1);
        GL11.glGetFloatv(GL11.GL_CURRENT_TEXTURE_COORDS, NOW);
        GlStateManager.activeTexture(GLX.GL_TEXTURE0);
        return (int) NOW[1] << 16 | (int) NOW[0];
    }

    static void light(int light) {
        GLX.glMultiTexCoord2f(GLX.GL_TEXTURE1, light & 0xFFFF, light >> 16 & 0xFFFF);
    }

    // Whether the game is using its image of the lights.
    static boolean lights() {
        GlStateManager.activeTexture(GLX.GL_TEXTURE1);
        boolean on = GL11.glIsEnabled(GL11.GL_TEXTURE_2D);
        GlStateManager.activeTexture(GLX.GL_TEXTURE0);
        return on;
    }

    // Returns how it was.
    static boolean lights(boolean on) {
        boolean was = lights();
        GlStateManager.activeTexture(GLX.GL_TEXTURE1);
        if (on) GlStateManager.enableTexture();
        else GlStateManager.disableTexture();
        GlStateManager.activeTexture(GLX.GL_TEXTURE0);
        return was;
    }

    static void usualBlend() {
        GlStateManager.blendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
    }

    // Blocks to the camera from where something is about to be drawn. 0 in the inventory, where things are drawn many times bigger than in the world.
    static float distance(float unit) {
        GL11.glGetFloatv(GL11.GL_MODELVIEW_MATRIX, NOW);
        float size = (float) Math.sqrt(NOW[0] * NOW[0] + NOW[1] * NOW[1] + NOW[2] * NOW[2]);
        return size > 4 * unit ? 0 : (float) Math.sqrt(NOW[12] * NOW[12] + NOW[13] * NOW[13] + NOW[14] * NOW[14]);
    }
}
*///?}
