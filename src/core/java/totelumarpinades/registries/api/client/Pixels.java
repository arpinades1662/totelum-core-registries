package totelumarpinades.registries.api.client;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

/** An image in memory, in ARGB. */
public final class Pixels {
    public final int width;
    public final int height;
    public final int[] argb;

    public Pixels(int width, int height) {
        this(width, height, new int[width * height]);
    }

    public Pixels(int width, int height, int[] argb) {
        if (argb.length != width * height) throw new IllegalArgumentException(argb.length + " pixels for " + width + "x" + height);
        this.width = width;
        this.height = height;
        this.argb = argb;
    }

    /** Reads a PNG from the jar of the class, for example "/assets/mymod/textures/item/gun.png". */
    public static Pixels load(Class<?> owner, String path) {
        try (InputStream in = owner.getResourceAsStream(path)) {
            if (in == null) throw new IllegalStateException("Missing image " + path);
            return read(in);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + path, e);
        }
    }

    /** Reads a PNG. Does not close the stream. */
    public static Pixels read(InputStream in) throws IOException {
        BufferedImage i = ImageIO.read(in);
        if (i == null) throw new IOException("Not an image");
        int w = i.getWidth(), h = i.getHeight();
        return new Pixels(w, h, i.getRGB(0, 0, w, h, null, 0, w));
    }

    /** Copies a rectangle from an image of the same size. */
    public void copy(Pixels from, int x, int y, int w, int h) {
        for (int j = y; j < y + h; j++) System.arraycopy(from.argb, j * from.width + x, argb, j * width + x, w);
    }
}