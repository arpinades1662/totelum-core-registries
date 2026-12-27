package totelumarpinades.registries.impl.client;

import org.apache.logging.log4j.LogManager;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL21;
import org.lwjgl.opengl.GLCapabilities;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import totelumarpinades.registries.internal.Backstage;

import java.io.IOException;
import java.io.InputStream;
import java.util.function.IntConsumer;

/**
 * A large image on its way to the graphics card. Another thread reads it, shrinks it and compresses it, and sends it in
 * small pieces, from the smallest level to the largest: no frame waits for it, and it can be seen before it is complete.
 * It only talks to OpenGL, so it can be tried without the game.
 */
public final class Picture implements Backstage.Job {
    @FunctionalInterface
    public interface Source {
        InputStream open() throws IOException;
    }

    /** At most, bytes that each piece sends in a frame. */
    private static final int PIECE = 1 << 19;
    /** Longest side of the first level that is worth seeing. */
    private static final int FIRST = 512;
    private static final int RGBA = 0, BC1 = 1, BC3 = 2, BC7 = 3;
    private static final int[] FORMATS = {GL11.GL_RGBA8, 0x83F0, 0x83F3, 0x8E8C};
    /** For a solid image and for one that lets see through. */
    private static int solid = -1, soft;
    private static int memory;
    private static float sharpness;
    private static int changes;

    private final String name;
    private final Source source;
    private final int texture;
    private final int most;
    private final boolean exact;
    private final IntConsumer bind;
    private volatile long wanted = System.nanoTime();
    private volatile boolean dropped;
    private volatile int goal;
    private volatile boolean missing;
    // Only the thread that draws touches these.
    private boolean busy;
    private int finest = 99;
    private int coarsest;
    private int longest;
    private int bits;
    private long bytes;

    /**
     * Only from the thread that draws. Until it is read, a second later at most, the texture has a middle color. It does not
     * start until it is {@link #want wanted}.
     *
     * @param texture number of the texture, just made
     * @param most    longest side, or 0 for what suits this graphics card
     * @param exact   its numbers mean something, such as heights: it is not compressed
     * @param bind    how to change the texture that is bound
     */
    public Picture(String name, Source source, int texture, int most, boolean exact, IntConsumer bind) {
        if (solid < 0) look();
        this.name = name;
        this.source = source;
        this.texture = texture;
        this.most = most > 0 ? most : suits();
        this.exact = exact;
        this.bind = bind;
        // It may be in the middle of a drawing.
        int before = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        try (MemoryStack s = MemoryStack.stackPush()) {
            bind.accept(texture);
            layout();
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
            GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA8, 1, 1, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, s.bytes((byte) 120, (byte) 96, (byte) 68, (byte) 255));
        }
        bind.accept(before);
    }

    /** What this graphics card can do. */
    private static void look() {
        GLCapabilities c = GL.getCapabilities();
        boolean s3 = c.GL_EXT_texture_compression_s3tc;
        solid = c.OpenGL42 || c.GL_ARB_texture_compression_bptc ? BC7 : s3 ? BC1 : RGBA;
        soft = s3 ? BC3 : RGBA;
        // Anisotropic filter: the hair stays sharp when it is seen from the side.
        sharpness = c.GL_EXT_texture_filter_anisotropic || c.OpenGL46 ? Math.min(8, GL11.glGetFloat(0x84FF)) : 1;
        int[] kb = new int[4];
        if (c.GL_NVX_gpu_memory_info) GL11.glGetIntegerv(0x9047, kb);
        else if (c.GL_ATI_meminfo) GL11.glGetIntegerv(0x87FC, kb);
        memory = kb[0] > 0 ? kb[0] / 1024 : 3000;
    }

    /** Memory of the graphics card, in megabytes, or a guess. */
    static int memory() {
        if (solid < 0) look();
        return memory;
    }

    private static int suits() {
        return memory >= 5500 ? 4096 : memory >= 1800 ? 2048 : 1024;
    }

    public boolean seen() {
        return finest == 0 || side() >= FIRST;
    }

    /** Pixels of the longest side of what is there. */
    public int side() {
        return finest == 99 ? 0 : longest >> finest;
    }

    /** The first level that can be seen. */
    int base() {
        return finest == 99 ? 0 : finest;
    }

    /** How many there are from that one on. */
    int levels() {
        return finest == 99 ? 1 : coarsest - finest + 1;
    }

    static float sharpness() {
        return sharpness;
    }

    /** How many times one of them has begun to look different. */
    static int changes() {
        return changes;
    }

    /** It does not exist or it is broken. The log has already said it. */
    public boolean missing() {
        return missing;
    }

    /** What it takes in the graphics card. */
    public long bytes() {
        return bytes;
    }

    /**
     * While it is used, each frame: it goes ahead of those that nobody is looking at.
     *
     * @param side how many pixels its longest side needs now. It never has less than a few hundred
     */
    public void want(int side) {
        wanted = System.nanoTime();
        if (busy || missing || finest == 0 || side <= side()) return;
        busy = true;
        goal = side;
        Backstage.start(this);
    }

    /** Lets its finest level go, with three quarters of what it takes. It comes back if it is wanted. @return if it could */
    public boolean shrink() {
        if (busy || side() / 2 < FIRST || finest >= coarsest) return false;
        int before = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        bind.accept(texture);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL12.GL_TEXTURE_BASE_LEVEL, finest + 1);
        int was = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, finest, GL11.GL_TEXTURE_WIDTH) * GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, finest, GL11.GL_TEXTURE_HEIGHT);
        GL11.glTexImage2D(GL11.GL_TEXTURE_2D, finest, GL11.GL_RGBA8, 0, 0, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, 0L);
        bind.accept(before);
        bytes -= was * (long) bits / 8;
        finest++;
        return true;
    }

    @Override
    public long wanted() {
        return wanted;
    }

    /** Nobody wants it any more. The texture belongs to whoever made it. */
    public void drop() {
        dropped = true;
    }

    // ------------------------------------------------- in another thread

    @Override
    public void run() {
        if (dropped) return;
        Levels read;
        try (InputStream in = source.open()) {
            read = new Levels(in, most);
        } catch (IOException | RuntimeException e) {
            LogManager.getLogger("totelumregistries").error("The texture {} cannot be read", name, e);
            missing = true;
            return;
        }
        try (Levels l = read) {
            // Blocks need sides that halve well.
            boolean even = (l.width & l.width - 1) == 0 && (l.height & l.height - 1) == 0;
            send(l, l.atLeast(Math.max(goal, FIRST)), exact || !even ? RGBA : l.clear ? soft : solid);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static int row(int format, int width) {
        return format == RGBA ? width * 4 : (width + 3) / 4 * (format == BC1 ? 8 : 16);
    }

    private static int rows(int format, int height) {
        return format == RGBA ? height : (height + 3) / 4;
    }

    /** The finest that may be sent is the 0 of the texture. @param upTo the finest that is wanted now */
    private void send(Levels l, int upTo, int format) throws InterruptedException {
        int first = l.first, count = l.count;
        long piece = MemoryUtil.nmemAllocChecked(Math.max(PIECE, row(format, l.wide(first))));
        try {
            int next = first + finest - 1;
            if (finest == 99) {
                // The smallest ones, all together.
                int small = count - 1;
                while (small > upTo && l.side(small - 1) <= 256) small--;
                long to = piece;
                for (int i = count - 1; i >= small; i--) {
                    int w = l.wide(i), h = l.tall(i);
                    pack(format, l.at[i], w, h, 0, rows(format, h), to);
                    to += row(format, w) * (long) rows(format, h);
                }
                int last = small;
                Backstage.onStage(() -> {
                    if (dropped) return;
                    longest = l.side(first);
                    bits = format == RGBA ? 32 : format == BC1 ? 4 : 8;
                    begin(count - 1 - first);
                    long at = piece;
                    for (int i = count - 1; i >= last; i--) {
                        int w = l.wide(i), h = l.tall(i);
                        room(i - first, w, h, format);
                        put(i - first, 0, w, h, rows(format, h), format, at);
                        at += row(format, w) * (long) rows(format, h);
                    }
                    complete(last - first);
                });
                next = small - 1;
            }
            for (int i = next; i >= upTo; i--) {
                int level = i - first, w = l.wide(i), h = l.tall(i), all = rows(format, h), some = Math.max(1, PIECE / row(format, w));
                for (int y = 0; y < all; y += some) {
                    if (dropped) return;
                    int from = y, now = Math.min(some, all - y);
                    pack(format, l.at[i], w, h, from, now, piece);
                    Backstage.onStage(() -> {
                        if (dropped) return;
                        bind.accept(texture);
                        if (from == 0) room(level, w, h, format);
                        put(level, from, w, h, now, format, piece);
                        if (from + now == all) complete(level);
                    });
                }
            }
            Backstage.onStage(() -> busy = false);
        } finally {
            MemoryUtil.nmemFree(piece);
        }
    }

    private static void pack(int format, long from, int width, int height, int first, int rows, long to) {
        if (format == BC7) Blocks.bc7(from, width, height, first, rows, to);
        else if (format == BC1) Blocks.bc1(from, width, height, first, rows, to);
        else if (format == BC3) Blocks.bc3(from, width, height, first, rows, to);
        else MemoryUtil.memCopy(from + first * (long) width * 4, to, rows * (long) width * 4);
    }

    // ------------------------------------------- in the thread that draws

    private void begin(int levels) {
        coarsest = levels;
        bind.accept(texture);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL12.GL_TEXTURE_MAX_LEVEL, levels);
        // Or some graphics cards lose the smallest one, or even crash: it measures the same as the brown one, that is still the first.
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL12.GL_TEXTURE_BASE_LEVEL, levels);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR_MIPMAP_LINEAR);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
        if (sharpness > 1) GL11.glTexParameterf(GL11.GL_TEXTURE_2D, 0x84FE, sharpness);
    }

    private void room(int level, int width, int height, int format) {
        GL11.glTexImage2D(GL11.GL_TEXTURE_2D, level, FORMATS[format], width, height, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, 0L);
        bytes += row(format, width) * (long) rows(format, height);
    }

    private static void put(int level, int first, int width, int height, int rows, int format, long from) {
        int y = format == RGBA ? first : first * 4, h = format == RGBA ? rows : Math.min(rows * 4, height - y);
        layout();
        if (format == RGBA) GL11.glTexSubImage2D(GL11.GL_TEXTURE_2D, level, 0, y, width, h, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, from);
        else GL13.nglCompressedTexSubImage2D(GL11.GL_TEXTURE_2D, level, 0, y, width, h, FORMATS[format], row(format, width) * rows, from);
    }

    /** The numbers come one after another: the game may have left something else. */
    private static void layout() {
        GL15.glBindBuffer(GL21.GL_PIXEL_UNPACK_BUFFER, 0);
        GL11.glPixelStorei(GL11.GL_UNPACK_ROW_LENGTH, 0);
        GL11.glPixelStorei(GL11.GL_UNPACK_SKIP_PIXELS, 0);
        GL11.glPixelStorei(GL11.GL_UNPACK_SKIP_ROWS, 0);
        GL11.glPixelStorei(GL11.GL_UNPACK_ALIGNMENT, 4);
    }

    /** That level is there: from now on nothing blurrier is used. */
    private void complete(int level) {
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL12.GL_TEXTURE_BASE_LEVEL, level);
        finest = level;
        changes++;
    }
}
