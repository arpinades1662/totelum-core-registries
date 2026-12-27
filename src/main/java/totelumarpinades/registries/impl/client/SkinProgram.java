package totelumarpinades.registries.impl.client;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL31;
import org.lwjgl.system.MemoryUtil;
import totelumarpinades.registries.api.client.CreatureLook;
import totelumarpinades.registries.api.client.SkinnedMesh;
import totelumarpinades.registries.internal.MeshBytes;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.charset.StandardCharsets;

/**
 * The program of the graphics card that bends the meshes and gives them fur. It only talks to OpenGL, so it can be tried
 * without the game. Images: 0, the skin; 1, the red flash of the blows; 2, the lights; 3, the stain; 4, the relief.
 */
public final class SkinProgram {
    /** What a draw is. */
    public static final int SKIN = 0, LOCKS = 1, LOCK_EDGES = 2;

    private static final int STRIDE = MeshBytes.STRIDE;
    private static final String[] IN = {"Position", "Normal", "Uv", "Tint", "Bone", "Weight", "Hair"}, IMAGES = {"Skin", "Flash", "Lights", "Stain", "Relief"};
    /** What the game keeps in the graphics card from 1.21.6 on, and where it is told to look for it: far from what the game uses. */
    private static final String[] BLOCKS = {"Projection", "Lighting", "Fog"};
    private static final int FIRST_BLOCK = 20;

    private final int id;
    private final FloatBuffer sent = MemoryUtil.memAllocFloat(MeshBytes.MOST_BONES * SkinnedMesh.MATRIX);
    private final FloatBuffer matrix = MemoryUtil.memAllocFloat(16);
    private final int proj, view, pose, turn, back, bones, fur, sway, coat, color, light0, light1, flashAt, lightAt, fogColor, fog, look, layersAt, relief, earth, earthFrom, earthHow;

    private static final class Kept extends Sent {
        int array;
        private int points;
        private int corners;

        Kept(SkinnedMesh mesh) {
            super(mesh);
        }

        static Kept of(SkinnedMesh mesh) {
            return mesh.handle instanceof Kept ? (Kept) mesh.handle : new Kept(mesh);
        }

        @Override
        protected void send(ByteBuffer p, ByteBuffer c) {
            int before = GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING), buffer = GL11.glGetInteger(GL15.GL_ARRAY_BUFFER_BINDING);
            array = GL30.glGenVertexArrays();
            points = GL15.glGenBuffers();
            corners = GL15.glGenBuffers();
            GL30.glBindVertexArray(array);
            GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, points);
            GL15.glBufferData(GL15.GL_ARRAY_BUFFER, p, GL15.GL_STATIC_DRAW);
            GL15.glBindBuffer(GL15.GL_ELEMENT_ARRAY_BUFFER, corners);
            GL15.glBufferData(GL15.GL_ELEMENT_ARRAY_BUFFER, c, GL15.GL_STATIC_DRAW);
            GL20.glVertexAttribPointer(0, 3, GL11.GL_FLOAT, false, STRIDE, 0);
            GL20.glVertexAttribPointer(1, 4, GL11.GL_BYTE, true, STRIDE, 12);
            GL20.glVertexAttribPointer(2, 2, GL11.GL_UNSIGNED_SHORT, true, STRIDE, 16);
            GL20.glVertexAttribPointer(3, 4, GL11.GL_UNSIGNED_BYTE, true, STRIDE, 20);
            GL30.glVertexAttribIPointer(4, 4, GL11.GL_UNSIGNED_BYTE, STRIDE, 24);
            GL20.glVertexAttribPointer(5, 4, GL11.GL_UNSIGNED_BYTE, true, STRIDE, 28);
            GL20.glVertexAttribPointer(6, 4, GL11.GL_BYTE, true, STRIDE, 32);
            for (int i = 0; i < IN.length; i++) GL20.glEnableVertexAttribArray(i);
            // What was there: the game remembers what it left, and does not always look.
            GL30.glBindVertexArray(before);
            GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, buffer);
        }

        @Override
        protected void free() {
            GL30.glDeleteVertexArrays(array);
            GL15.glDeleteBuffers(points);
            GL15.glDeleteBuffers(corners);
        }
    }

    /** @param blocks the projection, the lamps and the fog come in {@link #block}, and not in {@link #place}, {@link #lamps} and {@link #fog} */
    public SkinProgram(boolean blocks) throws IOException {
        id = GL20.glCreateProgram();
        int v = part(GL20.GL_VERTEX_SHADER, "creature.vsh", blocks), f = part(GL20.GL_FRAGMENT_SHADER, "creature.fsh", blocks);
        GL20.glAttachShader(id, v);
        GL20.glAttachShader(id, f);
        for (int i = 0; i < IN.length; i++) GL20.glBindAttribLocation(id, i, IN[i]);
        GL30.glBindFragDataLocation(id, 0, "result");
        GL20.glLinkProgram(id);
        GL20.glDeleteShader(v);
        GL20.glDeleteShader(f);
        if (GL20.glGetProgrami(id, GL20.GL_LINK_STATUS) == 0) throw new IOException(GL20.glGetProgramInfoLog(id));
        proj = at("Proj");
        view = at("View");
        pose = at("Pose");
        turn = at("Turn");
        back = at("Back");
        bones = at("Bones");
        fur = at("Fur");
        sway = at("Sway");
        coat = at("Coat");
        color = at("Color");
        light0 = at("Light0");
        light1 = at("Light1");
        flashAt = at("FlashAt");
        lightAt = at("LightAt");
        fogColor = at("FogColor");
        fog = at("Mist");
        look = at("Look");
        layersAt = at("Layers");
        relief = at("ReliefShown");
        earth = at("Earth");
        earthFrom = at("EarthFrom");
        earthHow = at("EarthHow");
        int before = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
        GL20.glUseProgram(id);
        for (int i = 0; i < IMAGES.length; i++) GL20.glUniform1i(at(IMAGES[i]), i);
        GL20.glUseProgram(before);
        for (int i = 0; blocks && i < BLOCKS.length; i++) GL31.glUniformBlockBinding(id, GL31.glGetUniformBlockIndex(id, BLOCKS[i]), FIRST_BLOCK + i);
    }

    private int at(String name) {
        return GL20.glGetUniformLocation(id, name);
    }

    private static int part(int kind, String name, boolean blocks) throws IOException {
        ByteArrayOutputStream all = new ByteArrayOutputStream();
        try (InputStream in = SkinProgram.class.getResourceAsStream("/assets/totelumregistries/shaders/" + name)) {
            if (in == null) throw new IOException("Missing " + name);
            byte[] some = new byte[4096];
            for (int n; (n = in.read(some)) > 0; ) all.write(some, 0, n);
        }
        int s = GL20.glCreateShader(kind);
        String text = new String(all.toByteArray(), StandardCharsets.UTF_8);
        // The version always goes first.
        GL20.glShaderSource(s, blocks ? text.replaceFirst("\n", "\n#define BLOCKS\n") : text);
        GL20.glCompileShader(s);
        if (GL20.glGetShaderi(s, GL20.GL_COMPILE_STATUS) == 0) throw new IOException(name + ": " + GL20.glGetShaderInfoLog(s));
        return s;
    }

    /** Whether the mesh is in the graphics card. If not, it starts to go there, without stopping the game. */
    public static boolean ready(SkinnedMesh mesh) {
        return Kept.of(mesh).ready(mesh);
    }

    public void use() {
        Sent.tidy();
        GL20.glUseProgram(id);
    }

    // What follows stays until it changes. All matrices go by columns, as OpenGL likes them.

    /** @param axes 16 numbers from the camera to the screen, 16 from the world to the camera, 16 of the place of the creature, 9 for its normals and 9 that undo the turn of the camera, if it is in the place */
    public void place(float[] axes) {
        GL20.glUniformMatrix4fv(proj, false, some(axes, 0, 16));
        GL20.glUniformMatrix4fv(view, false, some(axes, 16, 16));
        GL20.glUniformMatrix4fv(pose, false, some(axes, 32, 16));
        GL20.glUniformMatrix3fv(turn, false, some(axes, 48, 9));
        GL20.glUniformMatrix3fv(back, false, some(axes, 57, 9));
    }

    private FloatBuffer some(float[] from, int first, int count) {
        matrix.clear();
        matrix.put(from, first, count).flip();
        return matrix;
    }

    public void bones(float[] matrices, int count) {
        sent.clear();
        sent.put(matrices, 0, count * SkinnedMesh.MATRIX).flip();
        GL20.glUniform4fv(bones, sent);
    }

    /** @param light  as the game packs them: block and sky, 16 numbers apart per level */
    public void lights(int light, int overlay, float red, float green, float blue, float alpha) {
        GL20.glUniform2i(lightAt, (light & 0xFFFF) / 16, (light >> 16 & 0xFFFF) / 16);
        GL20.glUniform2i(flashAt, overlay & 0xFFFF, overlay >> 16 & 0xFFFF);
        GL20.glUniform4f(color, red, green, blue, alpha);
    }

    /** Where the light of the two lamps comes from. */
    public void lamps(float x0, float y0, float z0, float x1, float y1, float z1) {
        GL20.glUniform3f(light0, x0, y0, z0);
        GL20.glUniform3f(light1, x1, y1, z1);
    }

    /** @param shape 0, a sphere; 1, a cylinder; 2, a sphere that grows evenly; 3, without an end: the start is how thick it is */
    public void fog(float red, float green, float blue, float alpha, float start, float end, int shape) {
        GL20.glUniform4f(fogColor, red, green, blue, alpha);
        GL20.glUniform3f(fog, start, end, shape);
    }

    /** @param which 0, the projection; 1, the lamps; 2, the fog @param buffer its number, and what part of it */
    public static void block(int which, int buffer, long from, long size) {
        GL30.glBindBufferRange(GL31.GL_UNIFORM_BUFFER, FIRST_BLOCK + which, buffer, from, size);
    }

    /**
     * @param layers  of fur over the skin
     * @param stained the image of the stain is in its place
     * @param raised  and that of the relief
     */
    public void draw(SkinnedMesh mesh, CreatureLook l, int layers, boolean stained, boolean raised, int kind) {
        Kept k = Kept.of(mesh);
        k.now(mesh);
        GL20.glUniform3f(fur, l.fur, l.lean, Math.max(1, layers));
        GL20.glUniform3f(sway, l.swayX, l.swayY, l.swayZ);
        GL20.glUniform3f(coat, l.red, l.green, l.blue);
        GL20.glUniform1f(layersAt, layers);
        GL20.glUniform4f(look, l.wet, l.eyeShine, stained ? Math.min(1, l.stained) : 0, kind);
        GL20.glUniform1f(relief, raised ? Math.min(1, l.reliefShown) : 0);
        GL20.glUniform4f(earth, (l.dirtColor >> 16 & 255) / 255f, (l.dirtColor >> 8 & 255) / 255f, (l.dirtColor & 255) / 255f, Math.max(0, Math.min(1, l.dirt)));
        GL20.glUniform3f(earthFrom, l.dirtX, l.dirtY, l.dirtZ);
        GL20.glUniform3f(earthHow, l.mud, 1 / Math.max(0.01f, l.dirtPatch), Math.max(0, Math.min(1, l.dried)));
        GL30.glBindVertexArray(k.array);
        GL31.glDrawElementsInstanced(GL11.GL_TRIANGLES, k.count, k.small ? GL11.GL_UNSIGNED_SHORT : GL11.GL_UNSIGNED_INT, 0, 1 + layers);
    }
}
