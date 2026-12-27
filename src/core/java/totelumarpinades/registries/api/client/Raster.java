package totelumarpinades.registries.api.client;

import java.util.Arrays;

/**
 * A small 3D renderer that paints into {@link Pixels}, for previews inside a {@link UiScreen}. It does not touch the
 * graphics card, so it looks the same in every version. Not thread safe.
 */
public final class Raster {
    /** Samples per pixel and axis: smooths the edges. */
    private static final int SS = 2;
    private static final float AMBIENT = 0.45F;

    private final Pixels out;
    private final int w;
    private final int h;
    private final int[] color;
    private final float[] depth;
    private final float[] m = new float[9];
    private float scale;
    private float cx;
    private float cy;
    private float cz;

    public Raster(int width, int height) {
        out = new Pixels(width, height);
        w = width * SS;
        h = height * SS;
        color = new int[w * h];
        depth = new float[w * h];
        view(0, 0, 16, 0, 0, 0);
    }

    public void clear() {
        Arrays.fill(color, 0);
        Arrays.fill(depth, Float.NEGATIVE_INFINITY);
    }

    /**
     * Sets the camera, without perspective.
     *
     * @param yaw   degrees around the vertical axis
     * @param pitch degrees; positive looks from above
     * @param zoom  pixels per block
     * @param x     point of the model that stays in the center
     */
    public void view(float yaw, float pitch, float zoom, float x, float y, float z) {
        double a = Math.toRadians(yaw), b = Math.toRadians(pitch);
        float ca = (float) Math.cos(a), sa = (float) Math.sin(a), cb = (float) Math.cos(b), sb = (float) Math.sin(b);
        m[0] = ca;
        m[1] = 0;
        m[2] = sa;
        m[3] = sb * sa;
        m[4] = cb;
        m[5] = -sb * ca;
        m[6] = -cb * sa;
        m[7] = sb;
        m[8] = cb * ca;
        scale = zoom * SS;
        cx = x;
        cy = y;
        cz = z;
    }

    /** A brush for {@link ItemMesh} geometry. Y goes up. Pixels with alpha under 26 are holes, as in the game. */
    public Brush brush(Pixels texture, boolean glowing) {
        return new Brush() {
            private final float[] v = new float[4 * 5];
            private float light;
            private int n;
            private int tint = -1;

            @Override
            public void color(int argb) {
                tint = argb;
            }

            @Override
            public void vertex(float x, float y, float z, float tu, float tv, float nx, float ny, float nz) {
                float px = x - cx, py = y - cy, pz = z - cz;
                int k = n * 5;
                v[k] = w / 2F + scale * (m[0] * px + m[1] * py + m[2] * pz);
                v[k + 1] = h / 2F - scale * (m[3] * px + m[4] * py + m[5] * pz);
                v[k + 2] = m[6] * px + m[7] * py + m[8] * pz;
                v[k + 3] = tu * texture.width;
                v[k + 4] = tv * texture.height;
                if (n == 0) light = glowing ? 1 : shade(nx, ny, nz);
                if (++n < 4) return;
                n = 0;
                triangle(texture, light, tint, v, 0, 5, 10);
                triangle(texture, light, tint, v, 0, 10, 15);
            }
        };
    }

    /** One light from above and to the left of the viewer, and a weak one from the other side. */
    private float shade(float nx, float ny, float nz) {
        float x = m[0] * nx + m[1] * ny + m[2] * nz, y = m[3] * nx + m[4] * ny + m[5] * nz, z = m[6] * nx + m[7] * ny + m[8] * nz;
        float key = Math.max(0, -0.42F * x + 0.67F * y + 0.61F * z), fill = Math.max(0, 0.8F * x + 0.1F * y + 0.59F * z);
        return Math.min(1.1F, AMBIENT + 0.6F * key + 0.15F * fill);
    }

    private void triangle(Pixels t, float light, int tint, float[] v, int a, int b, int c) {
        float red = light * (tint >> 16 & 255) / 255, green = light * (tint >> 8 & 255) / 255, blue = light * (tint & 255) / 255;
        float ax = v[a], ay = v[a + 1], bx = v[b], by = v[b + 1], gx = v[c], gy = v[c + 1];
        float area = (bx - ax) * (gy - ay) - (gx - ax) * (by - ay);
        if (Math.abs(area) < 1e-6F) return;
        int x0 = Math.max(0, (int) Math.floor(Math.min(ax, Math.min(bx, gx)))), x1 = Math.min(w - 1, (int) Math.ceil(Math.max(ax, Math.max(bx, gx))));
        int y0 = Math.max(0, (int) Math.floor(Math.min(ay, Math.min(by, gy)))), y1 = Math.min(h - 1, (int) Math.ceil(Math.max(ay, Math.max(by, gy))));
        for (int y = y0; y <= y1; y++) {
            for (int x = x0; x <= x1; x++) {
                float px = x + 0.5F, py = y + 0.5F;
                float wb = ((px - ax) * (gy - ay) - (gx - ax) * (py - ay)) / area;
                float wc = ((bx - ax) * (py - ay) - (px - ax) * (by - ay)) / area;
                float wa = 1 - wb - wc;
                if (wa < 0 || wb < 0 || wc < 0) continue;
                float z = wa * v[a + 2] + wb * v[b + 2] + wc * v[c + 2];
                int at = y * w + x;
                if (z <= depth[at]) continue;
                int tx = (int) (wa * v[a + 3] + wb * v[b + 3] + wc * v[c + 3]), ty = (int) (wa * v[a + 4] + wb * v[b + 4] + wc * v[c + 4]);
                int texel = t.argb[Math.max(0, Math.min(t.height - 1, ty)) * t.width + Math.max(0, Math.min(t.width - 1, tx))];
                if (texel >>> 24 < 26) continue;
                depth[at] = z;
                color[at] = 0xFF000000 | lit(texel >> 16 & 255, red) << 16 | lit(texel >> 8 & 255, green) << 8 | lit(texel & 255, blue);
            }
        }
    }

    private static int lit(int channel, float light) {
        return Math.min(255, Math.round(channel * light));
    }

    /** Averages the samples. The result is reused: it changes with the next call. */
    public Pixels finish() {
        for (int y = 0; y < out.height; y++) {
            for (int x = 0; x < out.width; x++) {
                int n = 0, r = 0, g = 0, b = 0;
                for (int s = 0; s < SS * SS; s++) {
                    int c = color[(y * SS + s / SS) * w + x * SS + s % SS];
                    if (c == 0) continue;
                    n++;
                    r += c >> 16 & 255;
                    g += c >> 8 & 255;
                    b += c & 255;
                }
                out.argb[y * out.width + x] = n == 0 ? 0 : 255 * n / (SS * SS) << 24 | r / n << 16 | g / n << 8 | b / n;
            }
        }
        return out;
    }
}