package totelumarpinades.registries.impl.client;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL31;
import totelumarpinades.registries.api.client.CreatureLook;
import totelumarpinades.registries.api.client.SkinnedMesh;
import totelumarpinades.registries.internal.MeshBytes;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.FloatBuffer;
import java.nio.charset.StandardCharsets;

/** The program of the graphics card that bends the meshes and gives them fur, the same one as in the newer versions. It only talks to OpenGL. */
final class SkinProgram {
    /** What a draw is. */
    static final int SKIN = 0, LOCKS = 1, LOCK_EDGES = 2;
    /** Where it looks for each image. The skin goes first and the lights second, as the game has them. */
    static final int LIGHTS = 1, FLASH = 2, STAIN = 3, RELIEF = 4;
    static final String[] IN = {"Position", "Normal", "Uv", "Tint", "Bone", "Weight", "Hair"};
    private static final String[] IMAGES = {"Skin", "Lights", "Flash", "Stain", "Relief"};

    private final int id;
    private final FloatBuffer sent = BufferUtils.createFloatBuffer(MeshBytes.MOST_BONES * SkinnedMesh.MATRIX);
    private final FloatBuffer matrix = BufferUtils.createFloatBuffer(16);
    private final int proj, pose, turn, bones, fur, sway, coat, light0, light1, flashAt, lights, lightAt, fogColor, fog, look, layersAt, relief, earth, earthFrom, earthHow;

    SkinProgram() throws IOException {
        id = GL20.glCreateProgram();
        int v = part(GL20.GL_VERTEX_SHADER, "creature.vsh"), f = part(GL20.GL_FRAGMENT_SHADER, "creature.fsh");
        GL20.glAttachShader(id, v);
        GL20.glAttachShader(id, f);
        for (int i = 0; i < IN.length; i++) GL20.glBindAttribLocation(id, i, IN[i]);
        GL30.glBindFragDataLocation(id, 0, "result");
        GL20.glLinkProgram(id);
        GL20.glDeleteShader(v);
        GL20.glDeleteShader(f);
        if (GL20.glGetProgrami(id, GL20.GL_LINK_STATUS) == 0) throw new IOException(GL20.glGetProgramInfoLog(id, 8000));
        proj = at("Proj");
        pose = at("Pose");
        turn = at("Turn");
        bones = at("Bones");
        fur = at("Fur");
        sway = at("Sway");
        coat = at("Coat");
        light0 = at("Light0");
        light1 = at("Light1");
        flashAt = at("FlashAt");
        lights = at("Lights");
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
        // What never changes here: the turn of the camera is in the place of the creature.
        float[] same = {1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1};
        GL20.glUniformMatrix4(at("View"), false, some(same, 0, 16));
        GL20.glUniformMatrix3(at("Back"), false, some(new float[]{1, 0, 0, 0, 1, 0, 0, 0, 1}, 0, 9));
        GL20.glUniform4f(at("Color"), 1, 1, 1, 1);
        GL20.glUseProgram(before);
    }

    private int at(String name) {
        return GL20.glGetUniformLocation(id, name);
    }

    private static int part(int kind, String name) throws IOException {
        ByteArrayOutputStream all = new ByteArrayOutputStream();
        try (InputStream in = SkinProgram.class.getResourceAsStream("/assets/totelumregistries/shaders/" + name)) {
            if (in == null) throw new IOException("Missing " + name);
            byte[] some = new byte[4096];
            for (int n; (n = in.read(some)) > 0; ) all.write(some, 0, n);
        }
        int s = GL20.glCreateShader(kind);
        GL20.glShaderSource(s, new String(all.toByteArray(), StandardCharsets.UTF_8));
        GL20.glCompileShader(s);
        if (GL20.glGetShaderi(s, GL20.GL_COMPILE_STATUS) == 0) throw new IOException(name + ": " + GL20.glGetShaderInfoLog(s, 8000));
        return s;
    }

    void use() {
        Sent.tidy();
        GL20.glUseProgram(id);
    }

    // What follows stays until it changes. All matrices go by columns, as OpenGL likes them.

    /** @param axes 16 numbers from the camera to the screen, 16 from the creature to the camera and 9 for its normals */
    void place(float[] axes) {
        GL20.glUniformMatrix4(proj, false, some(axes, 0, 16));
        GL20.glUniformMatrix4(pose, false, some(axes, 16, 16));
        GL20.glUniformMatrix3(turn, false, some(axes, 32, 9));
    }

    private FloatBuffer some(float[] from, int first, int count) {
        matrix.clear();
        matrix.put(from, first, count).flip();
        return matrix;
    }

    void bones(float[] matrices, int count) {
        sent.clear();
        sent.put(matrices, 0, count * SkinnedMesh.MATRIX).flip();
        GL20.glUniform4(bones, sent);
    }

    /**
     * @param light as the game packs it, or -1 for all there can be: the first point of {@link #FLASH} is white
     * @param red   with the red of the blows, that is the second one
     */
    void lights(int light, boolean red) {
        GL20.glUniform1i(lights, light < 0 ? FLASH : LIGHTS);
        GL20.glUniform2i(lightAt, light < 0 ? 0 : (light & 0xFFFF) / 16, light < 0 ? 0 : (light >> 16 & 0xFFFF) / 16);
        GL20.glUniform2i(flashAt, red ? 1 : 0, 0);
    }

    /** Where the light of the two lamps comes from. */
    void lamps(float x0, float y0, float z0, float x1, float y1, float z1) {
        GL20.glUniform3f(light0, x0, y0, z0);
        GL20.glUniform3f(light1, x1, y1, z1);
    }

    /** @param shape 2, a sphere that grows evenly; 3, without an end: the start is how thick it is */
    void fog(float red, float green, float blue, float alpha, float start, float end, int shape) {
        GL20.glUniform4f(fogColor, red, green, blue, alpha);
        GL20.glUniform3f(fog, start, end, shape);
    }

    /**
     * @param layers  of fur over the skin
     * @param stained the image of the stain is in its place
     * @param raised  and that of the relief
     */
    void draw(SkinnedMesh mesh, CreatureLook l, int layers, boolean stained, boolean raised, int kind) {
        Sent s = Sent.of(mesh);
        s.now(mesh);
        GL20.glUniform3f(fur, l.fur, l.lean, Math.max(1, layers));
        GL20.glUniform3f(sway, l.swayX, l.swayY, l.swayZ);
        GL20.glUniform3f(coat, l.red, l.green, l.blue);
        GL20.glUniform1f(layersAt, layers);
        GL20.glUniform4f(look, l.wet, l.eyeShine, stained ? Math.min(1, l.stained) : 0, kind);
        GL20.glUniform1f(relief, raised ? Math.min(1, l.reliefShown) : 0);
        GL20.glUniform4f(earth, (l.dirtColor >> 16 & 255) / 255f, (l.dirtColor >> 8 & 255) / 255f, (l.dirtColor & 255) / 255f, Math.max(0, Math.min(1, l.dirt)));
        GL20.glUniform3f(earthFrom, l.dirtX, l.dirtY, l.dirtZ);
        GL20.glUniform3f(earthHow, l.mud, 1 / Math.max(0.01f, l.dirtPatch), Math.max(0, Math.min(1, l.dried)));
        GL30.glBindVertexArray(s.array);
        GL31.glDrawElementsInstanced(GL11.GL_TRIANGLES, s.count, s.small ? GL11.GL_UNSIGNED_SHORT : GL11.GL_UNSIGNED_INT, 0L, 1 + layers);
    }
}
