package totelumarpinades.registries.internal;

import totelumarpinades.registries.api.client.SkinnedMesh;

import java.nio.ByteBuffer;

/**
 * A mesh as the graphics cards want it. Each vertex: its place, three numbers of four bytes; and then, in fours of one
 * byte, the normal, the texture (two of two bytes), the color, the bones, their weights and the hair.
 */
public final class MeshBytes {
    /** Bytes of a vertex. */
    public static final int STRIDE = 36;
    /** The bones that a program of the graphics card takes: OpenGL does not promise room for more. */
    public static final int MOST_BONES = 72;

    private MeshBytes() {
    }

    /** An empty one does not go: some graphics cards do not take nothing. */
    public static boolean fits(SkinnedMesh m) {
        return m.faces > 0 && m.bones <= MOST_BONES;
    }

    /** Whether its triangles are written with two bytes per corner, and not four. */
    public static boolean small(SkinnedMesh m) {
        return m.vertices < 65536;
    }

    public static int points(SkinnedMesh m) {
        return m.vertices * STRIDE;
    }

    /** At most. */
    public static int corners(SkinnedMesh m) {
        return m.faces * 6 * (small(m) ? 2 : 4);
    }

    /** In any thread. The buffer has the order of the bytes of this computer. */
    public static void points(SkinnedMesh m, ByteBuffer v) {
        int[] part = new int[4];
        for (int i = 0; i < m.vertices; i++) {
            int s = i * SkinnedMesh.STRIDE, t = m.tint[i];
            v.putFloat(m.shape[s]).putFloat(m.shape[s + 1]).putFloat(m.shape[s + 2]);
            for (int j = 3; j < 6; j++) v.put((byte) Math.round(m.shape[s + j] * 127));
            v.put((byte) 0);
            v.putShort((short) Math.round(m.shape[s + 6] * 65535)).putShort((short) Math.round(m.shape[s + 7] * 65535));
            v.put((byte) (t >> 16)).put((byte) (t >> 8)).put((byte) t).put((byte) (t >>> 24));
            for (int j = 0; j < 4; j++) v.put((byte) m.bone[i * 4 + j]);
            // What is lost by rounding goes to the heaviest: they have to add up to 1, or the vertex would move a little.
            int left = 255, most = 0;
            for (int j = 0; j < 4; j++) {
                left -= part[j] = Math.round(m.weight[i * 4 + j] * 255);
                if (part[j] > part[most]) most = j;
            }
            part[most] = Math.max(0, Math.min(255, part[most] + left));
            for (int j = 0; j < 4; j++) v.put((byte) part[j]);
            for (int j = 0; j < 4; j++) v.put(m.hair == null ? 0 : (byte) Math.round(Math.max(-1, Math.min(1, m.hair[i * 4 + j])) * 127));
        }
    }

    /** Its triangles. @return how many corners */
    public static int corners(SkinnedMesh m, ByteBuffer e) {
        boolean small = small(m);
        int n = 0;
        for (int i = 0; i < m.corners.length; i += 4) {
            int a = m.corners[i], b = m.corners[i + 1], c = m.corners[i + 2], d = m.corners[i + 3];
            for (int k = 0; k < (c == d ? 3 : 6); k++, n++) {
                int x = k == 0 || k == 5 ? a : k == 1 ? b : k == 4 ? d : c;
                if (small) e.putShort((short) x);
                else e.putInt(x);
            }
        }
        return n;
    }
}
