//? if <1.8 {
package net.minecraft.client.renderer;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import java.nio.ByteBuffer;
import java.nio.FloatBuffer;

/** The later versions remember what they have told OpenGL. Here everything goes straight to it. */
public final class GlStateManager {
    private GlStateManager() {
    }

    private static void set(int what, boolean on) {
        if (on) GL11.glEnable(what);
        else GL11.glDisable(what);
    }

    public static void enableBlend() {
        set(GL11.GL_BLEND, true);
    }

    public static void disableBlend() {
        set(GL11.GL_BLEND, false);
    }

    public static void enableAlpha() {
        set(GL11.GL_ALPHA_TEST, true);
    }

    public static void disableAlpha() {
        set(GL11.GL_ALPHA_TEST, false);
    }

    public static void enableLighting() {
        set(GL11.GL_LIGHTING, true);
    }

    public static void disableLighting() {
        set(GL11.GL_LIGHTING, false);
    }

    public static void enableDepth() {
        set(GL11.GL_DEPTH_TEST, true);
    }

    public static void disableDepth() {
        set(GL11.GL_DEPTH_TEST, false);
    }

    public static void enableCull() {
        set(GL11.GL_CULL_FACE, true);
    }

    public static void disableCull() {
        set(GL11.GL_CULL_FACE, false);
    }

    public static void enableFog() {
        set(GL11.GL_FOG, true);
    }

    public static void disableFog() {
        set(GL11.GL_FOG, false);
    }

    public static void enableRescaleNormal() {
        set(GL12.GL_RESCALE_NORMAL, true);
    }

    public static void disableRescaleNormal() {
        set(GL12.GL_RESCALE_NORMAL, false);
    }

    public static void enableNormalize() {
        set(GL11.GL_NORMALIZE, true);
    }

    public static void disableNormalize() {
        set(GL11.GL_NORMALIZE, false);
    }

    public static void enableTexture2D() {
        set(GL11.GL_TEXTURE_2D, true);
    }

    public static void disableTexture2D() {
        set(GL11.GL_TEXTURE_2D, false);
    }

    public static void enableColorMaterial() {
        set(GL11.GL_COLOR_MATERIAL, true);
    }

    public static void disableColorMaterial() {
        set(GL11.GL_COLOR_MATERIAL, false);
    }

    public static void enablePolygonOffset() {
        set(GL11.GL_POLYGON_OFFSET_FILL, true);
    }

    public static void disablePolygonOffset() {
        set(GL11.GL_POLYGON_OFFSET_FILL, false);
    }

    public static void doPolygonOffset(float factor, float units) {
        GL11.glPolygonOffset(factor, units);
    }

    // The living things have no outline yet.
    public static void enableOutlineMode(int color) {
    }

    public static void disableOutlineMode() {
    }

    public static void alphaFunc(int how, float than) {
        GL11.glAlphaFunc(how, than);
    }

    public static void blendFunc(int from, int to) {
        GL11.glBlendFunc(from, to);
    }

    public static void tryBlendFuncSeparate(int from, int to, int fromAlpha, int toAlpha) {
        OpenGlHelper.glBlendFunc(from, to, fromAlpha, toAlpha);
    }

    public static void depthFunc(int how) {
        GL11.glDepthFunc(how);
    }

    public static void depthMask(boolean on) {
        GL11.glDepthMask(on);
    }

    public static void colorMask(boolean red, boolean green, boolean blue, boolean alpha) {
        GL11.glColorMask(red, green, blue, alpha);
    }

    public static void shadeModel(int how) {
        GL11.glShadeModel(how);
    }

    public static void color(float red, float green, float blue, float alpha) {
        GL11.glColor4f(red, green, blue, alpha);
    }

    public static void color(float red, float green, float blue) {
        GL11.glColor4f(red, green, blue, 1);
    }

    /** Nobody remembers it. */
    public static void resetColor() {
    }

    public static void setActiveTexture(int unit) {
        OpenGlHelper.setActiveTexture(unit);
    }

    public static void bindTexture(int name) {
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, name);
    }

    public static void glTexEnvi(int target, int what, int value) {
        GL11.glTexEnvi(target, what, value);
    }

    public static void matrixMode(int which) {
        GL11.glMatrixMode(which);
    }

    public static void loadIdentity() {
        GL11.glLoadIdentity();
    }

    public static void pushMatrix() {
        GL11.glPushMatrix();
    }

    public static void popMatrix() {
        GL11.glPopMatrix();
    }

    public static void getFloat(int what, FloatBuffer to) {
        GL11.glGetFloat(what, to);
    }

    public static void multMatrix(FloatBuffer by) {
        GL11.glMultMatrix(by);
    }

    public static void rotate(float angle, float x, float y, float z) {
        GL11.glRotatef(angle, x, y, z);
    }

    public static void scale(float x, float y, float z) {
        GL11.glScalef(x, y, z);
    }

    public static void scale(double x, double y, double z) {
        GL11.glScaled(x, y, z);
    }

    public static void translate(float x, float y, float z) {
        GL11.glTranslatef(x, y, z);
    }

    public static void translate(double x, double y, double z) {
        GL11.glTranslated(x, y, z);
    }

    public static void viewport(int x, int y, int width, int height) {
        GL11.glViewport(x, y, width, height);
    }

    public static void clear(int what) {
        GL11.glClear(what);
    }

    public static void clearColor(float red, float green, float blue, float alpha) {
        GL11.glClearColor(red, green, blue, alpha);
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
}
//?}
