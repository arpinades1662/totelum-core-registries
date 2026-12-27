package totelumarpinades.registries.impl.client;

import org.lwjgl.stb.STBDXT;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

/**
 * Compresses images into the blocks of 4x4 pixels that graphics cards read directly: they take a quarter of the memory or
 * less. The drivers can do it too, but only in the thread that draws, and it takes them long.
 *
 * <p>Pixels are four bytes: red, green, blue and alpha. Widths and heights are powers of two.
 */
final class Blocks {
    private Blocks() {
    }

    /** @param rows of blocks */
    static void bc1(long from, int width, int height, int first, int rows, long to) {
        dxt(from, width, height, first, rows, to, false);
    }

    /** With an alpha apart, twice the size. */
    static void bc3(long from, int width, int height, int first, int rows, long to) {
        dxt(from, width, height, first, rows, to, true);
    }

    private static void dxt(long from, int width, int height, int first, int rows, long to, boolean alpha) {
        try (MemoryStack s = MemoryStack.stackPush()) {
            long block = s.nmalloc(16, 64);
            for (int by = first; by < first + rows; by++) {
                for (int bx = 0; bx < (width + 3) / 4; bx++, to += alpha ? 16 : 8) {
                    for (int k = 0; k < 16; k++) MemoryUtil.memPutInt(block + k * 4, MemoryUtil.memGetInt(from + (Math.min(by * 4 + (k >> 2), height - 1) * (long) width + Math.min(bx * 4 + (k & 3), width - 1)) * 4));
                    STBDXT.nstb_compress_dxt_block(to, block, alpha ? 1 : 0, STBDXT.STB_DXT_HIGHQUAL);
                }
            }
        }
    }

    /**
     * BC7, a byte per pixel, for images that do not let see through: sixteen shades between two colors of each block. In
     * hair and skin the loss cannot be seen.
     */
    static void bc7(long from, int width, int height, int first, int rows, long to) {
        float[] r = new float[16], g = new float[16], b = new float[16];
        int[] index = new int[16], best = new int[16];
        for (int by = first; by < first + rows; by++) {
            for (int bx = 0; bx < (width + 3) / 4; bx++, to += 16) {
                float mr = 0, mg = 0, mb = 0;
                for (int k = 0; k < 16; k++) {
                    int c = MemoryUtil.memGetInt(from + (Math.min(by * 4 + (k >> 2), height - 1) * (long) width + Math.min(bx * 4 + (k & 3), width - 1)) * 4);
                    mr += r[k] = c & 255;
                    mg += g[k] = c >> 8 & 255;
                    mb += b[k] = c >> 16 & 255;
                }
                mr /= 16;
                mg /= 16;
                mb /= 16;
                // The line along which its colors are more spread.
                float rr = 0, rg = 0, rb = 0, gg = 0, gb = 0, bb = 0;
                for (int k = 0; k < 16; k++) {
                    float x = r[k] - mr, y = g[k] - mg, z = b[k] - mb;
                    rr += x * x;
                    rg += x * y;
                    rb += x * z;
                    gg += y * y;
                    gb += y * z;
                    bb += z * z;
                }
                float vr, vg, vb;
                if (rr >= gg && rr >= bb) {
                    vr = rr;
                    vg = rg;
                    vb = rb;
                } else if (gg >= bb) {
                    vr = rg;
                    vg = gg;
                    vb = gb;
                } else {
                    vr = rb;
                    vg = gb;
                    vb = bb;
                }
                float size = Math.max(Math.abs(vr), Math.max(Math.abs(vg), Math.abs(vb)));
                if (size < 1e-3f) {
                    vr = vg = vb = 1;
                } else {
                    for (int i = 0; i < 4; i++) {
                        vr /= size;
                        vg /= size;
                        vb /= size;
                        float x = rr * vr + rg * vg + rb * vb, y = rg * vr + gg * vg + gb * vb, z = rb * vr + gb * vg + bb * vb;
                        vr = x;
                        vg = y;
                        vb = z;
                        size = Math.max(1e-3f, Math.max(Math.abs(vr), Math.max(Math.abs(vg), Math.abs(vb))));
                    }
                }
                float l = 1 / (vr * vr + vg * vg + vb * vb), low = Float.MAX_VALUE, high = -Float.MAX_VALUE;
                for (int k = 0; k < 16; k++) {
                    float t = ((r[k] - mr) * vr + (g[k] - mg) * vg + (b[k] - mb) * vb) * l;
                    low = Math.min(low, t);
                    high = Math.max(high, t);
                }
                int e0 = pair(mr + vr * low, mg + vg * low, mb + vb * low), e1 = pair(mr + vr * high, mg + vg * high, mb + vb * high);
                float wrong = match(r, g, b, e0, e1, index);
                // With each pixel in its shade, which ends of the line would fit better.
                float aa = 0, ab = 0, cc = 0, r0 = 0, g0 = 0, b0 = 0, r1 = 0, g1 = 0, b1 = 0;
                for (int k = 0; k < 16; k++) {
                    float w = index[k] / 15f, v = 1 - w;
                    aa += v * v;
                    ab += v * w;
                    cc += w * w;
                    r0 += v * r[k];
                    g0 += v * g[k];
                    b0 += v * b[k];
                    r1 += w * r[k];
                    g1 += w * g[k];
                    b1 += w * b[k];
                }
                float det = aa * cc - ab * ab;
                if (det > 1e-3f) {
                    det = 1 / det;
                    int f0 = pair((cc * r0 - ab * r1) * det, (cc * g0 - ab * g1) * det, (cc * b0 - ab * b1) * det), f1 = pair((aa * r1 - ab * r0) * det, (aa * g1 - ab * g0) * det, (aa * b1 - ab * b0) * det);
                    if (match(r, g, b, f0, f1, best) < wrong) {
                        e0 = f0;
                        e1 = f1;
                        int[] x = index;
                        index = best;
                        best = x;
                    }
                }
                write(to, e0, e1, index);
            }
        }
    }

    /** A color with seven bits per channel; the eighth, shared with the alpha, is always 1. */
    private static int pair(float r, float g, float b) {
        return seven(r) | seven(g) << 8 | seven(b) << 16;
    }

    private static int seven(float x) {
        int q = (int) (x * 0.5f);
        return q < 0 ? 0 : Math.min(q, 127);
    }

    /** The shade of each pixel. @return the square of what is lost */
    private static float match(float[] r, float[] g, float[] b, int e0, int e1, int[] index) {
        float r0 = (e0 & 255) * 2 + 1, g0 = (e0 >> 8 & 255) * 2 + 1, b0 = (e0 >> 16) * 2 + 1, dr = (e1 & 255) * 2 + 1 - r0, dg = (e1 >> 8 & 255) * 2 + 1 - g0, db = (e1 >> 16) * 2 + 1 - b0;
        float l = dr * dr + dg * dg + db * db, k = l == 0 ? 0 : 15 / l, wrong = 0;
        for (int i = 0; i < 16; i++) {
            float x = r[i] - r0, y = g[i] - g0, z = b[i] - b0;
            int n = (int) ((x * dr + y * dg + z * db) * k + 0.5f);
            n = n < 0 ? 0 : Math.min(n, 15);
            index[i] = n;
            float w = n / 15f;
            x -= dr * w;
            y -= dg * w;
            z -= db * w;
            wrong += x * x + y * y + z * z;
        }
        return wrong;
    }

    /** Mode 6 of BC7: the first pixel has one bit less, so its shade has to be in the first half. */
    private static void write(long to, int e0, int e1, int[] index) {
        int flip = 0;
        if (index[0] > 7) {
            int x = e0;
            e0 = e1;
            e1 = x;
            flip = 15;
        }
        long low = 0x40L | (long) (e0 & 127) << 7 | (long) (e1 & 127) << 14 | (long) (e0 >> 8 & 127) << 21 | (long) (e1 >> 8 & 127) << 28 | (long) (e0 >> 16) << 35 | (long) (e1 >> 16) << 42 | 127L << 49 | 127L << 56 | 1L << 63;
        long high = 1L | (long) (index[0] ^ flip) << 1;
        for (int i = 1; i < 16; i++) high |= (long) (index[i] ^ flip) << i * 4;
        MemoryUtil.memPutLong(to, low);
        MemoryUtil.memPutLong(to + 8, high);
    }

    /** Half the size: each pixel, the middle of four. */
    static void half(long from, int width, int height, long to) {
        int w = Math.max(1, width / 2), h = Math.max(1, height / 2), dx = width > 1 ? 4 : 0;
        long dy = height > 1 ? width * 4L : 0;
        for (int y = 0; y < h; y++) {
            long a = from + y * 2L * width * 4;
            for (int x = 0; x < w; x++, a += 8, to += 4) {
                int c0 = MemoryUtil.memGetInt(a), c1 = MemoryUtil.memGetInt(a + dx), c2 = MemoryUtil.memGetInt(a + dy), c3 = MemoryUtil.memGetInt(a + dy + dx);
                int even = (c0 & 0xFF00FF) + (c1 & 0xFF00FF) + (c2 & 0xFF00FF) + (c3 & 0xFF00FF) + 0x20002, odd = (c0 >>> 8 & 0xFF00FF) + (c1 >>> 8 & 0xFF00FF) + (c2 >>> 8 & 0xFF00FF) + (c3 >>> 8 & 0xFF00FF) + 0x20002;
                MemoryUtil.memPutInt(to, even >>> 2 & 0xFF00FF | (odd >>> 2 & 0xFF00FF) << 8);
            }
        }
    }
}
