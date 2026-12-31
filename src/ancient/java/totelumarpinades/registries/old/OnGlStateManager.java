//? if >=1.8 <1.9 {
package totelumarpinades.registries.old;

import org.lwjgl.opengl.GL11;
import java.nio.ByteBuffer;

public final class OnGlStateManager {
    private OnGlStateManager() {
    }

    public static void glVertexPointer(int size, int type, int stride, ByteBuffer from) {
        GL11.glVertexPointer(size, type, stride, from);
    }

    public static void glColorPointer(int size, int type, int stride, ByteBuffer from) {
        GL11.glColorPointer(size, type, stride, from);
    }

    public static void glTexCoordPointer(int size, int type, int stride, ByteBuffer from) {
        GL11.glTexCoordPointer(size, type, stride, from);
    }

    public static void glNormalPointer(int type, int stride, ByteBuffer from) {
        GL11.glNormalPointer(type, stride, from);
    }

    public static void glEnableClientState(int what) {
        GL11.glEnableClientState(what);
    }

    public static void glDisableClientState(int what) {
        GL11.glDisableClientState(what);
    }

    public static void glDrawArrays(int mode, int first, int count) {
        GL11.glDrawArrays(mode, first, count);
    }

    public static void glTexEnvi(int target, int what, int value) {
        GL11.glTexEnvi(target, what, value);
    }

    // The outlines of 1.8 are only seen by those who watch, and have the color of the skin.
    public static void enableOutlineMode(int color) {
    }

    public static void disableOutlineMode() {
    }
}
//?}
