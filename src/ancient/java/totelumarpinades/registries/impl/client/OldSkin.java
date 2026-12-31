//? if <1.8 {
package totelumarpinades.registries.impl.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import java.nio.IntBuffer;
import java.util.Arrays;

/** The skin of the player in the shape of the later versions: here it is half as high, and both arms are the same one. */
final class OldSkin {
    private static final ResourceLocation MADE = new ResourceLocation("totelumregistries", "skin");
    private static final int SIZE = 64;

    private static DynamicTexture made;
    private static int[] last;
    private static long next;

    private OldSkin() {
    }

    static String of(ResourceLocation skin) {
        // It arrives from the network when it can.
        long now = System.currentTimeMillis();
        if (made != null && now < next) return MADE.toString();
        next = now + 1000;
        int was = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        Sheets.bind(skin);
        int wide = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_WIDTH), high = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_HEIGHT);
        if (wide != SIZE || high != SIZE / 2) {
            // Another mod has put it in the new shape, or it is bigger.
            GL11.glBindTexture(GL11.GL_TEXTURE_2D, was);
            return skin.toString();
        }
        IntBuffer read = BufferUtils.createIntBuffer(wide * high);
        GL11.glGetTexImage(GL11.GL_TEXTURE_2D, 0, GL12.GL_BGRA, GL12.GL_UNSIGNED_INT_8_8_8_8_REV, read);
        int[] from = new int[wide * high];
        read.get(from);
        if (made == null || !Arrays.equals(from, last)) {
            last = from;
            if (made == null) {
                made = new DynamicTexture(SIZE, SIZE);
                Minecraft.getMinecraft().getTextureManager().loadTexture(MADE, made);
            }
            int[] to = made.getTextureData();
            Arrays.fill(to, 0);
            System.arraycopy(from, 0, to, 0, from.length);
            limb(to, 0, 16);
            limb(to, 40, 32);
            made.updateDynamicTexture();
        }
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, was);
        return MADE.toString();
    }

    /** The other arm or leg, as in a mirror. */
    private static void limb(int[] p, int from, int to) {
        mirror(p, from + 4, 16, to + 4, 48, 4);
        mirror(p, from + 8, 16, to + 8, 48, 4);
        mirror(p, from + 8, 20, to, 52, 12);
        mirror(p, from + 4, 20, to + 4, 52, 12);
        mirror(p, from, 20, to + 8, 52, 12);
        mirror(p, from + 12, 20, to + 12, 52, 12);
    }

    private static void mirror(int[] p, int x, int y, int toX, int toY, int high) {
        for (int i = 0; i < high; i++) for (int k = 0; k < 4; k++) p[(toY + i) * SIZE + toX + 3 - k] = p[(y + i) * SIZE + x + k];
    }
}
//?}
