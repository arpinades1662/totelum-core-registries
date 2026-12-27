package totelumarpinades.registries.internal;

import totelumarpinades.registries.api.client.CreatureView;

/** Oval shadows on the ground. Those of the game are always round, which looks wrong under a long body. */
public final class Ovals {
    /** The blocks around the creature. */
    public interface Ground {
        /**
         * Whether a shadow can fall on that block.
         *
         * @param box how much of it is solid, from 0 to 1: from where to where along x, along z, and how high
         */
        boolean solid(int x, int y, int z, double[] box);

        /** From 0 to 15. */
        int light(int x, int y, int z);
    }

    public static final String IMAGE = "minecraft:textures/misc/shadow.png";
    private static final int MOST = 200;
    /** Six numbers per vertex, place and normal, and after all of them its texture and how dark it is, three per vertex. */
    public static final int EXTRA = MOST * 6, ROOM = MOST * 9;
    /** Blocks to the camera where they are gone. */
    private static final float FAR = 40;
    private static final double[] BOX = new double[5];

    private Ovals() {
    }

    /** From 0 to 1, or 0 if there must not be any. @param wanted what the player has chosen */
    public static float strength(float distance, boolean wanted) {
        // With a shader pack the sun already casts them.
        if (distance >= FAR || !wanted || ShaderPacks.inUse()) return 0;
        float k = distance / FAR;
        return 1 - k * k;
    }

    /** One square on top of each block it falls on, around the creature. @return how many vertices */
    public static int build(CreatureView v, Ground ground, float x, float z, float along, float across, float yaw, float strength, float[] out) {
        double r = Math.toRadians(yaw), cx = v.x + x, cz = v.z + z;
        float fx = (float) -Math.sin(r), fz = (float) Math.cos(r), lx = fz, lz = -fx;
        double hx = Math.sqrt(along * along * fx * fx + across * across * lx * lx), hz = Math.sqrt(along * along * fz * fz + across * across * lz * lz);
        int n = 0, top = (int) Math.floor(v.y + 0.9);
        for (int bx = (int) Math.floor(cx - hx); bx <= Math.floor(cx + hx); bx++) {
            for (int bz = (int) Math.floor(cz - hz); bz <= Math.floor(cz + hz); bz++) {
                for (int by = top; by > top - 3; by--) {
                    if (!ground.solid(bx, by - 1, bz, BOX)) continue;
                    double y = by - 1 + BOX[4];
                    float low = (float) (v.y - y), dark = strength * (1 - Math.max(0, low < 0 ? -low * 0.5f : low * 0.6f));
                    int light = ground.light(bx, by, bz);
                    if (dark > 0.02f && light > 3 && low > -1.2f && n + 4 <= MOST) {
                        float l = light / 15f;
                        n = square(v, out, n, bx + BOX[0], bz + BOX[2], bx + BOX[1], bz + BOX[3], y, cx, cz, fx, fz, lx, lz, along, across, dark * 0.5f * l / (4 - 3 * l));
                    }
                    // What is under this block does not see the sky.
                    break;
                }
            }
        }
        return n;
    }

    private static int square(CreatureView v, float[] out, int n, double x0, double z0, double x1, double z1, double y, double cx, double cz, float fx, float fz, float lx, float lz, float along, float across, float dark) {
        for (int k = 0; k < 4; k++, n++) {
            double px = k < 2 ? x0 : x1, pz = k == 0 || k == 3 ? z0 : z1;
            float dx = (float) (px - cx), dz = (float) (pz - cz);
            int i = n * 6, t = EXTRA + n * 3;
            out[i] = (float) (px - v.x);
            out[i + 1] = (float) (y - v.y);
            out[i + 2] = (float) (pz - v.z);
            out[i + 3] = 0;
            out[i + 4] = 1;
            out[i + 5] = 0;
            out[t] = (dx * fx + dz * fz) / (2 * along) + 0.5f;
            out[t + 1] = (dx * lx + dz * lz) / (2 * across) + 0.5f;
            out[t + 2] = Math.min(1, dark);
        }
        return n;
    }
}
