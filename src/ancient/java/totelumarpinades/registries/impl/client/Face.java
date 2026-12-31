//? if <1.8 {
package totelumarpinades.registries.impl.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** One side of a box of a model, already in its place. In blocks, and the picture from 0 to 16. */
final class Face {
    private static final String[] SIDES = {"down", "up", "north", "south", "west", "east"};
    private static final int[][] WAYS = {{0, -1, 0}, {0, 1, 0}, {0, 0, -1}, {0, 0, 1}, {-1, 0, 0}, {1, 0, 0}};
    /** Which of the two ends of the box each corner takes: 0 is the first of its three numbers and 1 the last. */
    private static final int[][] CORNERS = {
            {0, 0, 1, 0, 0, 0, 1, 0, 0, 1, 0, 1}, {0, 1, 0, 0, 1, 1, 1, 1, 1, 1, 1, 0}, {1, 1, 0, 1, 0, 0, 0, 0, 0, 0, 1, 0},
            {0, 1, 1, 0, 0, 1, 1, 0, 1, 1, 1, 1}, {0, 1, 0, 0, 0, 0, 0, 0, 1, 0, 1, 1}, {1, 1, 1, 1, 0, 1, 1, 0, 0, 1, 1, 0}};
    /** Less light on the sides than on the top. */
    static final float[] LIGHT = {0.5f, 1, 0.8f, 0.8f, 0.6f, 0.6f};

    final String texture;
    final float[] at = new float[12];
    final float[] uv = new float[8];
    float nx;
    float ny;
    float nz;
    /** Down, up, north, south, west and east, as the game counts them. */
    int side;
    /** If there is something solid on this side, it is not seen. -1 if it always is. */
    int against = -1;
    boolean shaded = true;

    Face(String texture) {
        this.texture = texture;
    }

    /** @param x, y as the later versions turn a model in the files of the blocks */
    static List<Face> of(JsonModel m, int x, int y) {
        List<Face> all = new ArrayList<>();
        float[] turn = Mats.times(Mats.turn(-y, 0, 1, 0), Mats.turn(-x, 1, 0, 0));
        if (m.elements != null) for (JsonElement e : m.elements) box(m, e.getAsJsonObject(), turn, all);
        return all;
    }

    private static void box(JsonModel m, JsonObject box, float[] turn, List<Face> to) {
        float[][] ends = {three(box, "from"), three(box, "to")};
        float[] own = own(box);
        boolean shaded = !box.has("shade") || box.get("shade").getAsBoolean();
        for (Map.Entry<String, JsonElement> f : box.getAsJsonObject("faces").entrySet()) {
            int side = side(f.getKey());
            JsonObject o = f.getValue().getAsJsonObject();
            String texture = m.texture(o.get("texture").getAsString());
            if (side < 0 || texture == null) continue;
            Face face = new Face(texture);
            face.shaded = shaded;
            float[] uv = o.has("uv") ? numbers(o.getAsJsonArray("uv")) : usual(side, ends[0], ends[1]);
            int round = o.has("rotation") ? o.get("rotation").getAsInt() / 90 : 0;
            for (int i = 0; i < 4; i++) {
                float[] p = new float[3];
                for (int a = 0; a < 3; a++) p[a] = ends[CORNERS[side][i * 3 + a]][a] / 16;
                if (own != null) p = point(own, p, 1);
                p = point(turn, new float[]{p[0] - 0.5f, p[1] - 0.5f, p[2] - 0.5f}, 1);
                for (int a = 0; a < 3; a++) face.at[i * 3 + a] = p[a] + 0.5f;
                int j = i + round & 3;
                face.uv[i * 2] = uv[j == 0 || j == 1 ? 0 : 2];
                face.uv[i * 2 + 1] = uv[j == 0 || j == 3 ? 1 : 3];
            }
            face.straight();
            if (o.has("cullface") && side(o.get("cullface").getAsString()) >= 0) {
                int[] w = WAYS[side(o.get("cullface").getAsString())];
                float[] p = point(turn, new float[]{w[0], w[1], w[2]}, 0);
                face.against = nearest(p[0], p[1], p[2]);
            }
            to.add(face);
        }
    }

    private static int side(String name) {
        for (int i = 0; i < SIDES.length; i++) if (SIDES[i].equals(name)) return i;
        return name.equals("bottom") ? 0 : name.equals("top") ? 1 : -1;
    }

    /** The turn of the box alone, or null. */
    private static float[] own(JsonObject box) {
        if (!box.has("rotation")) return null;
        JsonObject r = box.getAsJsonObject("rotation");
        if (!r.has("axis")) return null;
        float[] o = three(r, "origin");
        String axis = r.get("axis").getAsString();
        float angle = r.get("angle").getAsFloat(), x = axis.equals("x") ? 1 : 0, y = axis.equals("y") ? 1 : 0, z = axis.equals("z") ? 1 : 0;
        float[] m = Mats.turn(angle, x, y, z);
        if (r.has("rescale") && r.get("rescale").getAsBoolean()) {
            float more = (float) (1 / Math.cos(Math.toRadians(angle)));
            m = Mats.times(m, Mats.scale(x == 1 ? 1 : more, y == 1 ? 1 : more, z == 1 ? 1 : more));
        }
        return Mats.times(Mats.move(o[0] / 16, o[1] / 16, o[2] / 16), m, Mats.move(-o[0] / 16, -o[1] / 16, -o[2] / 16));
    }

    private static float[] usual(int side, float[] a, float[] b) {
        switch (side) {
            case 0: return new float[]{a[0], 16 - b[2], b[0], 16 - a[2]};
            case 1: return new float[]{a[0], a[2], b[0], b[2]};
            case 2: return new float[]{16 - b[0], 16 - b[1], 16 - a[0], 16 - a[1]};
            case 3: return new float[]{a[0], 16 - b[1], b[0], 16 - a[1]};
            case 4: return new float[]{a[2], 16 - b[1], b[2], 16 - a[1]};
            default: return new float[]{16 - b[2], 16 - b[1], 16 - a[2], 16 - a[1]};
        }
    }

    private static float[] three(JsonObject o, String name) {
        return o.has(name) ? numbers(o.getAsJsonArray(name)) : new float[3];
    }

    private static float[] numbers(JsonArray a) {
        float[] n = new float[a.size()];
        for (int i = 0; i < n.length; i++) n[i] = a.get(i).getAsFloat();
        return n;
    }

    /** @param moved 0 for a direction */
    static float[] point(float[] m, float[] p, float moved) {
        float[] r = new float[3];
        for (int i = 0; i < 3; i++) r[i] = m[i] * p[0] + m[4 + i] * p[1] + m[8 + i] * p[2] + m[12 + i] * moved;
        return r;
    }

    /** What is across it, from its own corners. */
    Face straight() {
        float ax = at[3] - at[0], ay = at[4] - at[1], az = at[5] - at[2], bx = at[6] - at[3], by = at[7] - at[4], bz = at[8] - at[5];
        nx = ay * bz - az * by;
        ny = az * bx - ax * bz;
        nz = ax * by - ay * bx;
        float n = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (n > 0) {
            nx /= n;
            ny /= n;
            nz /= n;
        }
        side = nearest(nx, ny, nz);
        return this;
    }

    private static int nearest(float x, float y, float z) {
        int best = 1;
        float most = -2;
        for (int i = 0; i < 6; i++) {
            float d = x * WAYS[i][0] + y * WAYS[i][1] + z * WAYS[i][2];
            if (d > most + 1e-4f) {
                most = d;
                best = i;
            }
        }
        return best;
    }

    static int[] way(int side) {
        return WAYS[side];
    }
}
//?}
