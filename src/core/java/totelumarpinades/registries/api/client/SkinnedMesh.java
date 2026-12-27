package totelumarpinades.registries.api.client;

/**
 * Geometry that bends with its bones, up to four per vertex. Positions in blocks, texture from 0 to 1.
 * The game draws faces of four vertices: a triangle repeats its last one and costs the same as a square.
 *
 * @since 1.2.0
 */
public final class SkinnedMesh {
    /** Numbers of each vertex in {@link #shape}: x, y, z, normal x, y, z, u, v. */
    public static final int STRIDE = 8;
    /** Numbers of each bone in the matrices: three rows of four, the last one of each row is the shift. */
    public static final int MATRIX = 12;

    public final int vertices;
    public final int faces;
    public final int bones;
    public final float[] shape;
    /** Four per vertex. */
    public final short[] bone;
    /** Four per vertex; they add up to 1. */
    public final float[] weight;
    /** Color of each vertex as 0xAARRGGBB, multiplied by the texture. */
    public final int[] tint;
    /**
     * Direction of the hair along the skin and its length from 0 to 1, four numbers per vertex, or null if it has none.
     * Negative lengths are bare and wet: -1, an eye; about -0.5, a nose or a tongue.
     */
    public final float[] hair;
    /** Four vertices per face. */
    public final int[] corners;
    /** Blocks that the whole side of the texture would cover on it, on average: what tells how sharp the texture has to be. */
    public final float spread;
    /** For the renderer: whatever it keeps about this mesh, such as its place in the graphics card. */
    public Object handle;

    public SkinnedMesh(int bones, float[] shape, short[] bone, float[] weight, int[] tint, float[] hair, int[] corners) {
        this.vertices = shape.length / STRIDE;
        this.faces = corners.length / 4;
        this.bones = bones;
        if (shape.length % STRIDE != 0 || corners.length % 4 != 0 || bone.length != vertices * 4 || weight.length != vertices * 4 || tint.length != vertices || hair != null && hair.length != vertices * 4) {
            throw new IllegalArgumentException("The parts of the mesh do not match");
        }
        for (int c : corners) if (c < 0 || c >= vertices) throw new IllegalArgumentException("There is no vertex " + c);
        for (short b : bone) if (b < 0 || b >= bones) throw new IllegalArgumentException("There is no bone " + b);
        this.shape = shape;
        this.bone = bone;
        this.weight = weight;
        this.tint = tint;
        this.hair = hair;
        this.corners = corners;
        double skin = 0, paint = 0;
        for (int i = 0; i < corners.length; i += 4) {
            int a = corners[i] * STRIDE, b = corners[i + 1] * STRIDE, c = corners[i + 2] * STRIDE;
            float x = shape[b] - shape[a], y = shape[b + 1] - shape[a + 1], z = shape[b + 2] - shape[a + 2], u = shape[b + 6] - shape[a + 6], v = shape[b + 7] - shape[a + 7];
            float x1 = shape[c] - shape[a], y1 = shape[c + 1] - shape[a + 1], z1 = shape[c + 2] - shape[a + 2], u1 = shape[c + 6] - shape[a + 6], v1 = shape[c + 7] - shape[a + 7];
            float p = y * z1 - z * y1, q = z * x1 - x * z1, r = x * y1 - y * x1;
            skin += Math.sqrt(p * p + q * q + r * r);
            paint += Math.abs(u * v1 - v * u1);
        }
        this.spread = paint > 1e-9 ? (float) Math.sqrt(skin / paint) : 1;
    }

    /** Bends the mesh: position and normal of each vertex, six numbers, in {@code out}. */
    public void bend(float[] matrices, float[] out) {
        float[] s = shape, w = weight;
        short[] b = bone;
        for (int v = 0, i = 0, k = 0, o = 0; v < vertices; v++, i += STRIDE, k += 4, o += 6) {
            float m0 = 0, m1 = 0, m2 = 0, m3 = 0, m4 = 0, m5 = 0, m6 = 0, m7 = 0, m8 = 0, m9 = 0, m10 = 0, m11 = 0;
            for (int j = k; j < k + 4; j++) {
                float f = w[j];
                if (f == 0) continue;
                int m = b[j] * MATRIX;
                m0 += matrices[m] * f;
                m1 += matrices[m + 1] * f;
                m2 += matrices[m + 2] * f;
                m3 += matrices[m + 3] * f;
                m4 += matrices[m + 4] * f;
                m5 += matrices[m + 5] * f;
                m6 += matrices[m + 6] * f;
                m7 += matrices[m + 7] * f;
                m8 += matrices[m + 8] * f;
                m9 += matrices[m + 9] * f;
                m10 += matrices[m + 10] * f;
                m11 += matrices[m + 11] * f;
            }
            float x = s[i], y = s[i + 1], z = s[i + 2], nx = s[i + 3], ny = s[i + 4], nz = s[i + 5];
            out[o] = m0 * x + m1 * y + m2 * z + m3;
            out[o + 1] = m4 * x + m5 * y + m6 * z + m7;
            out[o + 2] = m8 * x + m9 * y + m10 * z + m11;
            float a = m0 * nx + m1 * ny + m2 * nz, c = m4 * nx + m5 * ny + m6 * nz, d = m8 * nx + m9 * ny + m10 * nz;
            float l = a * a + c * c + d * d;
            l = l > 1e-12f ? 1 / (float) Math.sqrt(l) : 0;
            out[o + 3] = a * l;
            out[o + 4] = c * l;
            out[o + 5] = d * l;
        }
    }
}
