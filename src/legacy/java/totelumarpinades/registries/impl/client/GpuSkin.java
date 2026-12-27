package totelumarpinades.registries.impl.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.util.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GLContext;
import totelumarpinades.registries.api.Totelum;
import totelumarpinades.registries.api.client.CreatureLook;
import totelumarpinades.registries.api.client.SkinnedMesh;
import totelumarpinades.registries.internal.Bending;
import totelumarpinades.registries.internal.MeshBytes;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;

/**
 * Bends the meshes in the graphics card, with fur: they are sent once, and then each frame only sends the bones. 1.12.2 draws
 * without programs, so everything that this one needs to know is asked to OpenGL, and all it touches goes back as it was.
 * With shader packs the meshes are bent in the processor.
 */
final class GpuSkin {
    private static final FloatBuffer READ = BufferUtils.createFloatBuffer(16);
    private static final float[] AXES = new float[41], SEEN = new float[16], LAMPS = new float[6];
    /** What there was in the places of its images, or -1 where nothing has been put yet. */
    private static final int[] BEFORE = {-1, -1, -1, -1, -1};

    private static SkinProgram program;
    private static boolean tried;
    /** The program is on: it is done once for each creature, and {@link #close} undoes it. */
    private static boolean open;
    private static ResourceLocation skin;
    /** The bones that the program has now. Most meshes of a creature share them, but not all. */
    private static float[] bones;
    private static int flash;
    private static int programBefore;
    private static int arrayBefore;

    private GpuSkin() {
    }

    static boolean works() {
        if (!tried) {
            tried = true;
            try {
                // Those of Apple stay at 2.1, and the oldest ones too.
                if (GLContext.getCapabilities().OpenGL33) program = new SkinProgram();
                else LogManager.getLogger(Totelum.ID).info("The creatures will be bent in the processor: this needs OpenGL 3.3 and here there is {}", GL11.glGetString(GL11.GL_VERSION));
            } catch (IOException | RuntimeException | LinkageError e) {
                LogManager.getLogger(Totelum.ID).warn("The creatures will be bent in the processor: this graphics card does not take the program", e);
            }
        }
        return program != null;
    }

    static boolean ready(SkinnedMesh mesh) {
        return Sent.of(mesh).ready(mesh);
    }

    /**
     * After the last mesh of the creature, and before anything else draws, {@link #close} has to be called.
     *
     * @param fresh  the first mesh of this creature in this frame: what is common to all of them is sent again
     * @param layers of fur over the skin
     * @param loose  strips with see-through edges
     * @param side   pixels that its images need to look sharp
     * @param place  of the creature, as {@link Bending} reads it
     * @param red    with the red of the blows
     * @param far    blocks to the camera
     */
    static void draw(SkinnedMesh mesh, ResourceLocation texture, float[] matrices, CreatureLook look, boolean fresh, int layers, boolean loose, int side, float[] place, int light, boolean red, float far) {
        ResourceLocation stain = !loose && look.stain != null && look.stained > 0.004f ? SmoothTexture.over(look.stain, false, side) : null;
        ResourceLocation relief = !loose && look.relief != null && look.reliefShown > 0.004f ? SmoothTexture.over(look.relief, true, side) : null;
        if (!open) open();
        if (texture != skin) Sheets.bind(skin = texture);
        if (stain != null) image(SkinProgram.STAIN, number(stain));
        if (relief != null) image(SkinProgram.RELIEF, number(relief));
        if (fresh) tell(place, light, red, far);
        // All of them: the next mesh may share them and have more.
        if (fresh || matrices != bones) program.bones(bones = matrices, Math.min(matrices.length / SkinnedMesh.MATRIX, MeshBytes.MOST_BONES));
        program.draw(mesh, look, loose ? 0 : layers, stain != null, relief != null, loose ? SkinProgram.LOCKS : SkinProgram.SKIN);
        if (loose) {
            // Their soft edges, without hiding what is behind.
            GlStateManager.depthMask(false);
            program.draw(mesh, look, 0, false, false, SkinProgram.LOCK_EDGES);
            GlStateManager.depthMask(true);
        }
    }

    private static void open() {
        open = true;
        programBefore = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
        arrayBefore = GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING);
        // It chooses by itself what is not seen.
        GlStateManager.disableAlpha();
        GlStateManager.enableBlend();
        Sheets.usualBlend();
        if (flash == 0) flash = points();
        image(SkinProgram.FLASH, flash);
        program.use();
    }

    /** Leaves everything as it was. */
    static void close() {
        if (!open) return;
        open = false;
        skin = null;
        bones = null;
        GL20.glUseProgram(programBefore);
        GL30.glBindVertexArray(arrayBefore);
        for (int i = 0; i < BEFORE.length; i++) {
            if (BEFORE[i] < 0) continue;
            image(i, BEFORE[i]);
            BEFORE[i] = -1;
        }
        GlStateManager.disableBlend();
        GlStateManager.enableAlpha();
        // What has come from an array leaves the current color of OpenGL in the air.
        GlStateManager.resetColor();
        GlStateManager.color(1, 1, 1, 1);
    }

    /** Not through the game, that believes to know what there is in each place: at the end it is right again. */
    private static void image(int where, int texture) {
        GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit + where);
        if (BEFORE[where] < 0) BEFORE[where] = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, texture);
        GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
    }

    private static int number(ResourceLocation texture) {
        return Minecraft.getMinecraft().getTextureManager().getTexture(texture).getGlTextureId();
    }

    /** Two points: white, that changes nothing, and the red of the blows, that covers as much as in the rest of the game. */
    private static int points() {
        int t = GL11.glGenTextures(), before = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, t);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL12.GL_TEXTURE_MAX_LEVEL, 0);
        ByteBuffer b = BufferUtils.createByteBuffer(8);
        b.put((byte) 255).put((byte) 255).put((byte) 255).put((byte) 255).put((byte) 255).put((byte) 0).put((byte) 0).put((byte) 179).flip();
        Picture.layout();
        GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA8, 2, 1, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, b);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, before);
        return t;
    }

    private static FloatBuffer read(int which) {
        READ.clear();
        GL11.glGetFloat(which, READ);
        return READ;
    }

    /** What the game has told OpenGL for its own way of drawing. */
    private static void tell(float[] place, int light, boolean red, float far) {
        read(GL11.GL_PROJECTION_MATRIX).get(AXES, 0, 16);
        read(GL11.GL_MODELVIEW_MATRIX).get(SEEN);
        for (int c = 0; c < 4; c++) for (int r = 0; r < 4; r++) AXES[16 + c * 4 + r] = turned(r, place, c * 4) + SEEN[12 + r] * place[c * 4 + 3];
        // In the inventory things are drawn many times bigger.
        float size = (float) Math.sqrt(SEEN[0] * SEEN[0] + SEEN[1] * SEEN[1] + SEEN[2] * SEEN[2]);
        for (int c = 0; c < 3; c++) for (int r = 0; r < 3; r++) AXES[32 + c * 3 + r] = turned(r, place, 16 + c * 3) / size;
        program.place(AXES);

        // Where the game does not use its image of the lights, everything has all of it.
        GlStateManager.setActiveTexture(OpenGlHelper.lightmapTexUnit);
        boolean lit = GL11.glIsEnabled(GL11.GL_TEXTURE_2D);
        GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
        program.lights(lit ? light : -1, red);
        lamp(GL11.GL_LIGHT0, 0);
        lamp(GL11.GL_LIGHT1, 3);
        program.lamps(LAMPS[0], LAMPS[1], LAMPS[2], LAMPS[3], LAMPS[4], LAMPS[5]);
        fog(far);
    }

    private static float turned(int row, float[] by, int at) {
        return SEEN[row] * by[at] + SEEN[4 + row] * by[at + 1] + SEEN[8 + row] * by[at + 2];
    }

    /** OpenGL keeps it as the camera sees it. */
    private static void lamp(int which, int at) {
        READ.clear();
        GL11.glGetLight(which, GL11.GL_POSITION, READ);
        float x = READ.get(0), y = READ.get(1), z = READ.get(2), l = Math.max(1e-6f, (float) Math.sqrt(x * x + y * y + z * z));
        LAMPS[at] = x / l;
        LAMPS[at + 1] = y / l;
        LAMPS[at + 2] = z / l;
    }

    private static void fog(float far) {
        if (!GL11.glIsEnabled(GL11.GL_FOG)) {
            program.fog(0, 0, 0, 0, 0, 1, 2);
            return;
        }
        int mode = GL11.glGetInteger(GL11.GL_FOG_MODE);
        float start = 0, end = 0;
        if (mode == GL11.GL_LINEAR) {
            start = GL11.glGetFloat(GL11.GL_FOG_START);
            end = GL11.glGetFloat(GL11.GL_FOG_END);
        } else {
            start = GL11.glGetFloat(GL11.GL_FOG_DENSITY);
            if (mode == GL11.GL_EXP) {
                // The program does not have this one, that of the water. Around the creature, a straight line is almost the same.
                float thick = Math.max(1e-6f, start), clear = (float) Math.exp(Math.min(30, thick * far));
                start = far - (clear - 1) / thick;
                end = start + clear / thick;
            }
        }
        FloatBuffer c = read(GL11.GL_FOG_COLOR);
        program.fog(c.get(0), c.get(1), c.get(2), 1, start, end, mode == GL11.GL_EXP2 ? 3 : 2);
    }
}
