package totelumarpinades.registries.internal;

import totelumarpinades.registries.api.client.Puff;

/** Every {@link Puff} that there is now. It knows nothing about the game, so it can be tried without it. */
public final class PuffField {
    /** Numbers of each vertex: x, y, z from the camera, u, v, red, green, blue, how solid it is and its light, as the game packs it. */
    public static final int VERTEX = 10;
    private static final int MOST = 1500;
    /** Blocks where they are gone. */
    private static final float FAR = 96;
    /** The image has four clouds, two by two. A picture that turns only uses the round middle of its square. */
    private static final float CELL = 0.25f * 0.7071f;

    private static final class One {
        double x, y, z, px, py, pz, ground;
        double vx, vy, vz;
        float drag, weight, life, age, size, grown, solid, turn, spin, bright;
        int color, light, picture;
    }

    private final One[] all = new One[MOST];
    private int count;
    private float step = 0.05f;
    private int seed = 1;

    /** Always the same ones: here it does not matter, and it costs nothing. */
    private float some() {
        seed = seed * 1103515245 + 12345;
        return (seed >>> 8 & 0xFFFF) / 65536f;
    }

    /**
     * @param bright from 0 to 1, how it is lit where it appears
     * @param light  the same as the game packs it, for whoever draws it with the light of the game
     */
    public void add(Puff p, float bright, int light) {
        if (!(p.life > 0) || !(p.solid > 0)) return;
        // When there is no room, the one that is closest to its end leaves.
        int at = count;
        if (count == MOST) {
            at = 0;
            for (int i = 1; i < MOST; i++) if (all[i].life - all[i].age < all[at].life - all[at].age) at = i;
        } else {
            count++;
        }
        One o = all[at];
        if (o == null) o = all[at] = new One();
        o.x = o.px = p.x;
        o.y = o.py = p.y;
        o.z = o.pz = p.z;
        o.ground = p.ground;
        o.vx = p.speedX;
        o.vy = p.speedY;
        o.vz = p.speedZ;
        o.drag = p.drag;
        o.weight = p.weight;
        o.life = p.life;
        o.age = 0;
        o.size = p.size;
        o.grown = p.grown;
        o.solid = Math.min(1, p.solid);
        o.color = p.color;
        o.turn = some() * 6.2832f;
        o.spin = (some() - 0.5f) * 0.9f / Math.max(0.3f, p.grown);
        o.picture = (int) (some() * 4);
        o.bright = bright;
        o.light = light;
    }

    public int count() {
        return count;
    }

    public void clear() {
        count = 0;
    }

    /** @param dt seconds since the last time */
    public void tick(float dt) {
        step = dt;
        for (int i = 0; i < count; i++) {
            One o = all[i];
            o.age += dt;
            if (o.age >= o.life) {
                all[i--] = all[--count];
                all[count] = o;
                continue;
            }
            double keep = Math.exp(-o.drag * dt);
            o.vx *= keep;
            o.vy = o.vy * keep - o.weight * dt;
            o.vz *= keep;
            o.px = o.x;
            o.py = o.y;
            o.pz = o.z;
            o.x += o.vx * dt;
            o.y += o.vy * dt;
            o.z += o.vz * dt;
            o.turn += o.spin * dt;
            // It spreads over the ground instead of going under it.
            double low = o.ground + 0.25 * o.size;
            if (o.y < low && o.vy < 0) {
                o.y = Math.max(o.y, Math.min(o.py, low));
                o.vy = 0;
            }
        }
    }

    /** Numbers that {@link #build} may need. */
    public int room() {
        return count * 8 * VERTEX;
    }

    /**
     * Four vertices per face, seen from the front.
     *
     * @param yaw     of the camera, in degrees, as the game counts them
     * @param partial from 0, the tick before, to 1, the last one
     * @param lit     the color already carries the light
     * @return how many vertices
     */
    public int build(double cx, double cy, double cz, float yaw, float pitch, float partial, boolean lit, float[] out) {
        double a = Math.toRadians(yaw), b = Math.toRadians(pitch);
        float sa = (float) Math.sin(a), ca = (float) Math.cos(a), sb = (float) Math.sin(b), cb = (float) Math.cos(b);
        float fx = -sa * cb, fy = -sb, fz = ca * cb, rx = -ca, rz = -sa, ux = -sa * sb, uy = cb, uz = ca * sb;
        int n = 0;
        for (int i = 0; i < count; i++) {
            One o = all[i];
            float x = (float) (o.px + (o.x - o.px) * partial - cx), y = (float) (o.py + (o.y - o.py) * partial - cy), z = (float) (o.pz + (o.z - o.pz) * partial - cz);
            float s = Math.max(0, o.age - step * (1 - partial)) / o.life, left = 1 - s, r = o.size + (o.grown - o.size) * (1 - left * left);
            float far = (float) Math.sqrt(x * x + y * y + z * z);
            if (far > FAR || x * fx + y * fy + z * fz < -r) continue;
            // Right in front of the eyes it would cover the whole screen.
            float solid = o.solid * Math.min(1, s * 9) * (float) Math.pow(left, 1.3) * Math.min(1, Math.max(0, far / r - 0.25f) * 0.7f) * Math.min(1, (FAR - far) / 24);
            if (solid < 0.004f) continue;
            float rise = r * uy, floor = rise > 1e-3f ? (float) (o.ground - cy - y) / rise : -9;
            if (floor > 0.9f) continue;
            float cos = (float) Math.cos(o.turn), sin = (float) Math.sin(o.turn), u = (o.picture & 1) * 0.5f + 0.25f, v = (o.picture >> 1) * 0.5f + 0.25f, k = lit ? o.bright : 1;
            float red = (o.color >> 16 & 255) / 255f * k, green = (o.color >> 8 & 255) / 255f * k, blue = (o.color & 255) / 255f * k;
            // From the ground, where there is nothing left of it, to its top.
            float t0 = Math.max(-1, floor), middle = floor > -1 ? Math.min(1, floor + 0.7f) : 1;
            for (int part = 0; part < (middle < 1 ? 2 : 1); part++) {
                for (int c = 0; c < 4; c++) {
                    float across = c == 0 || c == 3 ? -1 : 1, up = c < 2 ? part == 0 ? t0 : middle : part == 0 ? middle : 1;
                    float shade = 0.86f + 0.14f * up;
                    int w = n++ * VERTEX;
                    out[w] = x + (rx * across + ux * up) * r;
                    out[w + 1] = y + uy * up * r;
                    out[w + 2] = z + (rz * across + uz * up) * r;
                    out[w + 3] = u + (across * cos - up * sin) * CELL;
                    out[w + 4] = v - (across * sin + up * cos) * CELL;
                    out[w + 5] = red * shade;
                    out[w + 6] = green * shade;
                    out[w + 7] = blue * shade;
                    out[w + 8] = part == 0 && c < 2 && floor > -1 ? 0 : solid;
                    out[w + 9] = o.light;
                }
            }
        }
        return n;
    }
}
