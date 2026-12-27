package totelumarpinades.registries.impl.client;

import javax.imageio.ImageIO;
import javax.imageio.stream.ImageInputStream;
import javax.imageio.stream.MemoryCacheImageInputStream;
import java.awt.image.BufferedImage;
import java.awt.image.ComponentSampleModel;
import java.awt.image.DataBuffer;
import java.awt.image.DataBufferByte;
import java.awt.image.IndexColorModel;
import java.awt.image.Raster;
import java.awt.image.SampleModel;
import java.io.IOException;
import java.io.InputStream;
import java.nio.IntBuffer;

/**
 * An image that has just been read, with its smaller versions, one byte per channel. In any thread. The whole image may
 * take a hundred megabytes, so it goes away as soon as it is known that nobody wants it so sharp.
 */
final class Levels {
    final int width;
    final int height;
    final int count;
    /** The largest one that is not longer than the limit. */
    final int first;
    private Whole whole;
    /** Red first, as the graphics cards read them. The first one is in {@link #whole}. */
    private final int[][] at = new int[16][];
    private int[] line = new int[0];

    /**
     * @param most the limit of its longest side
     * @param side how many pixels its longest side needs now: what is larger is not kept
     */
    Levels(InputStream from, int most, int side) throws IOException {
        // Otherwise it would first write each image to the disk.
        ImageInputStream in = new MemoryCacheImageInputStream(from);
        BufferedImage image = ImageIO.read(in);
        if (image == null) {
            in.close();
            throw new IOException("Not an image");
        }
        width = image.getWidth();
        height = image.getHeight();
        count = 32 - Integer.numberOfLeadingZeros(Math.max(width, height));
        whole = new Whole(image);
        int first = 0;
        while (first < count - 1 && side(first) > most) first++;
        this.first = first;
        int upTo = atLeast(side);
        if (count > 1) at[1] = halfOfWhole();
        if (upTo > 0) whole = null;
        for (int i = 2; i < count; i++) {
            at[i] = half(at[i - 1], wide(i - 1), tall(i - 1));
            if (i <= upTo) at[i - 1] = null;
        }
    }

    int wide(int level) {
        return Math.max(1, width >> level);
    }

    int tall(int level) {
        return Math.max(1, height >> level);
    }

    int side(int level) {
        return Math.max(wide(level), tall(level));
    }

    /** The smallest one that still has that many pixels along its longest side, or the largest that is allowed. */
    int atLeast(int side) {
        int i = first;
        while (i < count - 1 && Math.max(width, height) >> i + 1 >= side) i++;
        return i;
    }

    /** Copies some rows of a level that is wanted. */
    void put(int level, int row, int rows, IntBuffer to) {
        int w = wide(level);
        if (level > 0) {
            to.put(at[level], row * w, rows * w);
            return;
        }
        if (line.length < w) line = new int[w];
        for (int y = row; y < row + rows; y++) {
            whole.row(y, line);
            to.put(line, 0, w);
        }
    }

    private int[] halfOfWhole() {
        int w = wide(1), h = tall(1);
        int[] out = new int[w * h], up = new int[width], down = new int[width];
        for (int y = 0; y < h; y++) {
            whole.row(2 * y, up);
            whole.row(Math.min(2 * y + 1, height - 1), down);
            half(up, 0, down, 0, width > 1 ? 1 : 0, out, y * w, w);
        }
        return out;
    }

    private static int[] half(int[] from, int width, int height) {
        int w = Math.max(1, width / 2), h = Math.max(1, height / 2);
        int[] out = new int[w * h];
        for (int y = 0; y < h; y++) half(from, 2 * y * width, from, Math.min(2 * y + 1, height - 1) * width, width > 1 ? 1 : 0, out, y * w, w);
        return out;
    }

    /** Each pixel, the middle of four. */
    private static void half(int[] up, int u, int[] down, int d, int step, int[] out, int o, int w) {
        for (int end = o + w; o < end; o++, u += 2, d += 2) {
            int c0 = up[u], c1 = up[u + step], c2 = down[d], c3 = down[d + step];
            int even = (c0 & 0xFF00FF) + (c1 & 0xFF00FF) + (c2 & 0xFF00FF) + (c3 & 0xFF00FF) + 0x20002, odd = (c0 >>> 8 & 0xFF00FF) + (c1 >>> 8 & 0xFF00FF) + (c2 >>> 8 & 0xFF00FF) + (c3 >>> 8 & 0xFF00FF) + 0x20002;
            out[o] = even >>> 2 & 0xFF00FF | (odd >>> 2 & 0xFF00FF) << 8;
        }
    }

    /** The image as Java leaves it. Its numbers are read as they are: Java would correct the colors of some of them. */
    private static final class Whole {
        private final BufferedImage image;
        private final Raster raster;
        private final int bands;
        /** Null if they are not plain bytes. */
        private byte[] bytes;
        private int start, pixel, line, red, green, blue, alpha = -1;
        private int[] some = new int[0];

        Whole(BufferedImage image) {
            this.image = image;
            raster = image.getRaster();
            bands = raster.getNumBands();
            SampleModel m = raster.getSampleModel();
            DataBuffer all = raster.getDataBuffer();
            if (image.getColorModel() instanceof IndexColorModel || !(m instanceof ComponentSampleModel) || !(all instanceof DataBufferByte) || all.getNumBanks() != 1) return;
            ComponentSampleModel c = (ComponentSampleModel) m;
            int[] at = c.getBandOffsets();
            bytes = ((DataBufferByte) all).getData();
            start = all.getOffset() - raster.getSampleModelTranslateY() * c.getScanlineStride() - raster.getSampleModelTranslateX() * c.getPixelStride();
            pixel = c.getPixelStride();
            line = c.getScanlineStride();
            red = at[0];
            green = at[bands < 3 ? 0 : 1];
            blue = at[bands < 3 ? 0 : 2];
            if (bands == 2 || bands == 4) alpha = at[bands - 1];
        }

        void row(int y, int[] out) {
            int w = raster.getWidth();
            if (bytes != null) {
                for (int x = 0, i = start + y * line; x < w; x++, i += pixel) {
                    out[x] = bytes[i + red] & 255 | (bytes[i + green] & 255) << 8 | (bytes[i + blue] & 255) << 16 | (alpha < 0 ? 255 : bytes[i + alpha] & 255) << 24;
                }
            } else if (image.getColorModel() instanceof IndexColorModel) {
                image.getRGB(0, y, w, 1, out, 0, w);
                for (int x = 0; x < w; x++) out[x] = out[x] & 0xFF00FF00 | out[x] >> 16 & 255 | (out[x] & 255) << 16;
            } else {
                if (some.length < w * bands) some = new int[w * bands];
                raster.getPixels(raster.getMinX(), raster.getMinY() + y, w, 1, some);
                int down = Math.max(0, raster.getSampleModel().getSampleSize(0) - 8);
                for (int x = 0, i = 0; x < w; x++, i += bands) {
                    int r = some[i] >> down, g = bands < 3 ? r : some[i + 1] >> down, b = bands < 3 ? r : some[i + 2] >> down, a = bands == 2 || bands == 4 ? some[i + bands - 1] >> down : 255;
                    out[x] = r | g << 8 | b << 16 | a << 24;
                }
            }
        }
    }
}
