package totelumarpinades.registries.internal;

import totelumarpinades.registries.api.client.CreatureLook;
import totelumarpinades.registries.api.client.SkinnedMesh;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * The earth on the coat for the meshes that the processor bends, vertex by vertex: the graphics card does it better by
 * itself. Here it can only darken the color, never cover it.
 */
public final class Soil {
    /** The patches of each mesh: they never change. */
    private static final Map<SkinnedMesh, float[]> PATCHES = new WeakHashMap<>();

    private Soil() {
    }

    public static float[] of(SkinnedMesh mesh, CreatureLook look) {
        return PATCHES.computeIfAbsent(mesh, m -> {
            float[] p = new float[m.vertices];
            float k = 1 / Math.max(0.01f, look.dirtPatch);
            for (int i = 0, s = 0; i < p.length; i++, s += SkinnedMesh.STRIDE) {
                float x = m.shape[s] * k, y = m.shape[s + 1] * k, z = m.shape[s + 2] * k;
                p[i] = 0.6f * patch(x, y, z) + 0.4f * patch(x * 2.7f + 17.3f, y * 2.7f + 17.3f, z * 2.7f + 17.3f);
            }
            return p;
        });
    }

    /** The color of that vertex with what has stuck to it. */
    public static int tint(SkinnedMesh mesh, int vertex, float patch, CreatureLook look) {
        int s = vertex * SkinnedMesh.STRIDE + 3, t = mesh.tint[vertex];
        float edge = 0.90f - 0.76f * Math.min(1, look.dirt), from = mesh.shape[s] * look.dirtX + mesh.shape[s + 1] * look.dirtY + mesh.shape[s + 2] * look.dirtZ;
        float k = Math.max(0, Math.min(1, (patch + from - edge + 0.13f) / 0.26f));
        if (mesh.hair != null) k *= Math.max(0, Math.min(1, (mesh.hair[vertex * 4 + 3] + 0.30f) / 0.20f));
        if (k <= 0) return t;
        int r = t & 0xFF000000;
        for (int bit = 0; bit <= 16; bit += 8) {
            float dirt = Math.min(1, (look.dirtColor >> bit & 255) / 255f * 1.35f);
            r |= Math.round((t >> bit & 255) * (1 + (dirt - 1) * 0.85f * k)) << bit;
        }
        return r;
    }

    private static float patch(float x, float y, float z) {
        int i = (int) Math.floor(x), j = (int) Math.floor(y), k = (int) Math.floor(z);
        float u = soft(x - i), v = soft(y - j), w = soft(z - k);
        float a = mix(mix(dice(i, j, k), dice(i + 1, j, k), u), mix(dice(i, j + 1, k), dice(i + 1, j + 1, k), u), v);
        float b = mix(mix(dice(i, j, k + 1), dice(i + 1, j, k + 1), u), mix(dice(i, j + 1, k + 1), dice(i + 1, j + 1, k + 1), u), v);
        return mix(a, b, w);
    }

    private static float soft(float f) {
        return f * f * (3 - 2 * f);
    }

    private static float mix(float a, float b, float s) {
        return a + (b - a) * s;
    }

    private static float dice(int x, int y, int z) {
        int h = x * 374761393 + y * 668265263 + z * 1274126177;
        h = (h ^ h >>> 13) * 1103515245;
        return (h >>> 9 & 0xFFFF) / 65535f;
    }
}
