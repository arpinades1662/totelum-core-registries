package totelumarpinades.registries.internal;

import totelumarpinades.registries.api.client.CreatureLook;
import totelumarpinades.registries.api.client.SkinnedMesh;

/** Bends a mesh in the processor: it works in every version and with every shader pack. */
public final class Bending {
    /** Takes the corners of the faces, four by four. */
    public interface Out {
        void vertex(float x, float y, float z, int argb, float u, float v, int overlay, int light, float nx, float ny, float nz);
    }

    /** Numbers of a place: sixteen of its matrix and nine of the one of its normals, both by columns. */
    public static final int PLACE = 25;

    private static float[] room = new float[0];

    private Bending() {
    }

    /** Somewhere to write this many numbers, only until someone else asks for it. From the thread that draws. */
    public static float[] room(int numbers) {
        if (room.length < numbers) room = new float[numbers];
        return room;
    }

    /**
     * @param place of the creature, from the axes of its bones to where the camera sees it
     * @param alpha 1, or less to put it over what is already drawn
     */
    public static void put(SkinnedMesh mesh, float[] matrices, CreatureLook look, float alpha, float[] place, int light, int overlay, Out out) {
        float[] b = room(mesh.vertices * 6), s = mesh.shape, hair = look.eyeShine > 0 ? mesh.hair : null;
        mesh.bend(matrices, b);
        place(b, mesh.vertices, place);
        int[] tint = mesh.tint;
        boolean toned = alpha == 1 && (look.red != 1 || look.green != 1 || look.blue != 1);
        int glow = Math.max(light & 0xFFFF, Math.round(look.eyeShine * 15) * 16) | light & 0xFFFF0000;
        float[] soil = look.dirt > 0.02f && alpha == 1 ? Soil.of(mesh, look) : null;
        for (int c : mesh.corners) {
            int i = c * 6, u = c * SkinnedMesh.STRIDE + 6, t = tint[c];
            if (alpha < 1) t = t & 0xFFFFFF | (int) ((t >>> 24) * alpha) << 24;
            if (soil != null) t = Soil.tint(mesh, c, soil[c], look);
            if (toned) {
                float k = mesh.hair == null ? 1 : Math.max(0, Math.min(1, (mesh.hair[c * 4 + 3] + 0.3f) / 0.2f));
                t = t & 0xFF000000 | times(t >> 16, look.red, k) << 16 | times(t >> 8, look.green, k) << 8 | times(t, look.blue, k);
            }
            out.vertex(b[i], b[i + 1], b[i + 2], t, s[u], s[u + 1], overlay, hair != null && hair[c * 4 + 3] < -0.9f ? glow : light, b[i + 3], b[i + 4], b[i + 5]);
        }
    }

    private static int times(int channel, float by, float how) {
        return Math.min(255, Math.round((channel & 255) * (1 + (by - 1) * how)));
    }

    /** Moves positions and normals, six numbers per vertex. */
    public static void place(float[] b, int vertices, float[] m) {
        float a0 = m[0], a1 = m[4], a2 = m[8], a3 = m[12], b0 = m[1], b1 = m[5], b2 = m[9], b3 = m[13], c0 = m[2], c1 = m[6], c2 = m[10], c3 = m[14];
        float d0 = m[16], d1 = m[19], d2 = m[22], e0 = m[17], e1 = m[20], e2 = m[23], f0 = m[18], f1 = m[21], f2 = m[24];
        for (int i = 0, end = vertices * 6; i < end; i += 6) {
            float x = b[i], y = b[i + 1], z = b[i + 2], nx = b[i + 3], ny = b[i + 4], nz = b[i + 5];
            b[i] = a0 * x + a1 * y + a2 * z + a3;
            b[i + 1] = b0 * x + b1 * y + b2 * z + b3;
            b[i + 2] = c0 * x + c1 * y + c2 * z + c3;
            b[i + 3] = d0 * nx + d1 * ny + d2 * nz;
            b[i + 4] = e0 * nx + e1 * ny + e2 * nz;
            b[i + 5] = f0 * nx + f1 * ny + f2 * nz;
        }
    }
}
