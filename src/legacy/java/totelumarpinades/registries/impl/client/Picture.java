package totelumarpinades.registries.impl.client;

import net.minecraft.client.renderer.GlStateManager;
import org.apache.logging.log4j.LogManager;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.ContextCapabilities;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL21;
import org.lwjgl.opengl.GLContext;
import totelumarpinades.registries.internal.Backstage;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.IntBuffer;

/**
 * A large image on its way to the graphics card. Another thread reads it, shrinks it and sends it in small pieces, from the
 * smallest level to the largest: no frame waits for it, and it can be seen before it is complete.
 */
final class Picture implements Backstage.Job {
    @FunctionalInterface
    interface Source {
        InputStream open() throws IOException;
    }

    /** At most, bytes that each piece sends in a frame. */
    private static final int PIECE = 1 << 19;
    /** Longest side of the first level that is worth seeing. */
    private static final int FIRST = 512;
    private static int memory;
    private static float sharpness;

    private final String name;
    private final Source source;
    private final int texture;
    private final int most;
    private volatile long wanted = System.nanoTime();
    private volatile boolean dropped;
    private volatile int goal;
    private volatile boolean missing;
    // Only the thread that draws touches these.
    private boolean busy;
    private int finest = 99;
    private int coarsest;
    private int wide;
    private int tall;
    private long bytes;

    /**
     * Only from the thread that draws. Until it is read, a second later at most, the texture has a middle color. It does not
     * start until it is {@link #want wanted}.
     *
     * @param texture number of the texture, just made
     * @param most    longest side, or 0 for what suits this graphics card
     */
    Picture(String name, Source source, int texture, int most) {
        this.name = name;
        this.source = source;
        this.texture = texture;
        this.most = most > 0 ? most : suits();
        // It may be in the middle of a drawing.
        int before = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        GlStateManager.bindTexture(texture);
        layout();
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
        ByteBuffer brown = BufferUtils.createByteBuffer(4);
        brown.put((byte) 120).put((byte) 96).put((byte) 68).put((byte) 255).flip();
        GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA8, 1, 1, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, brown);
        GlStateManager.bindTexture(before);
    }

    /** What this graphics card can do. */
    private static void look() {
        ContextCapabilities c = GLContext.getCapabilities();
        // Anisotropic filter: the hair stays sharp when it is seen from the side.
        sharpness = c.GL_EXT_texture_filter_anisotropic ? Math.min(8, GL11.glGetFloat(0x84FF)) : 1;
        IntBuffer kb = BufferUtils.createIntBuffer(16);
        if (c.GL_NVX_gpu_memory_info) GL11.glGetInteger(0x9047, kb);
        else if (c.GL_ATI_meminfo) GL11.glGetInteger(0x87FC, kb);
        memory = kb.get(0) > 0 ? kb.get(0) / 1024 : 3000;
    }

    /** Memory of the graphics card, in megabytes, or a guess. */
    static int memory() {
        if (memory == 0) look();
        return memory;
    }

    /** Here they are not compressed: they take four times as much as in the newer versions. */
    private static int suits() {
        return memory() >= 7500 ? 4096 : memory() >= 2500 ? 2048 : 1024;
    }

    boolean seen() {
        return finest == 0 || side() >= FIRST;
    }

    /** Pixels of the longest side of what is there. */
    int side() {
        return finest == 99 ? 0 : Math.max(wide, tall) >> finest;
    }

    /** It does not exist or it is broken. The log has already said it. */
    boolean missing() {
        return missing;
    }

    /** What it takes in the graphics card. */
    long bytes() {
        return bytes;
    }

    /**
     * While it is used, each frame: it goes ahead of those that nobody is looking at.
     *
     * @param side how many pixels its longest side needs now. It never has less than a few hundred
     */
    void want(int side) {
        wanted = System.nanoTime();
        if (busy || missing || finest == 0 || side <= side()) return;
        busy = true;
        goal = side;
        Backstage.start(this);
    }

    /** Lets its finest level go, with three quarters of what it takes. It comes back if it is wanted. @return if it could */
    boolean shrink() {
        if (busy || side() / 2 < FIRST || finest >= coarsest) return false;
        int before = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        GlStateManager.bindTexture(texture);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL12.GL_TEXTURE_BASE_LEVEL, finest + 1);
        GL11.glTexImage2D(GL11.GL_TEXTURE_2D, finest, GL11.GL_RGBA8, 0, 0, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, (ByteBuffer) null);
        GlStateManager.bindTexture(before);
        bytes -= Math.max(1, wide >> finest) * 4L * Math.max(1, tall >> finest);
        finest++;
        return true;
    }

    @Override
    public long wanted() {
        return wanted;
    }

    /** Nobody wants it any more. The texture belongs to whoever made it. */
    void drop() {
        dropped = true;
    }

    // ------------------------------------------------- in another thread

    @Override
    public void run() {
        if (dropped) return;
        Levels read;
        try (InputStream in = source.open()) {
            read = new Levels(in, most, Math.max(goal, FIRST));
        } catch (IOException | RuntimeException e) {
            LogManager.getLogger("totelumregistries").error("The texture {} cannot be read", name, e);
            missing = true;
            return;
        }
        try {
            send(read, read.atLeast(Math.max(goal, FIRST)));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /** The finest that may be sent is the 0 of the texture. @param upTo the finest that is wanted now */
    private void send(Levels l, int upTo) throws InterruptedException {
        int first = l.first, count = l.count, next = first + finest - 1;
        ByteBuffer piece = ByteBuffer.allocateDirect(Math.max(PIECE, l.wide(first) * 4)).order(ByteOrder.LITTLE_ENDIAN);
        IntBuffer pixels = piece.asIntBuffer();
        if (finest == 99) {
            // The smallest ones, all together.
            int small = count - 1;
            while (small > upTo && l.side(small - 1) <= 256) small--;
            for (int i = count - 1; i >= small; i--) l.put(i, 0, l.tall(i), pixels);
            int last = small;
            Backstage.onStage(() -> {
                if (dropped) return;
                wide = l.wide(first);
                tall = l.tall(first);
                begin(count - 1 - first);
                int at = 0;
                for (int i = count - 1; i >= last; i--) {
                    int w = l.wide(i), h = l.tall(i);
                    room(i - first, w, h);
                    put(i - first, 0, w, h, piece, at);
                    at += w * h * 4;
                }
                complete(last - first);
            });
            next = small - 1;
        }
        for (int i = next; i >= upTo; i--) {
            int level = i - first, w = l.wide(i), h = l.tall(i), some = Math.max(1, PIECE / (w * 4));
            for (int y = 0; y < h; y += some) {
                if (dropped) return;
                int from = y, now = Math.min(some, h - y);
                pixels.clear();
                l.put(i, from, now, pixels);
                Backstage.onStage(() -> {
                    if (dropped) return;
                    GlStateManager.bindTexture(texture);
                    if (from == 0) room(level, w, h);
                    put(level, from, w, now, piece, 0);
                    if (from + now == h) complete(level);
                });
            }
        }
        Backstage.onStage(() -> busy = false);
    }

    // ------------------------------------------- in the thread that draws

    private void begin(int levels) {
        coarsest = levels;
        GlStateManager.bindTexture(texture);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL12.GL_TEXTURE_MAX_LEVEL, levels);
        // Or some graphics cards lose the smallest one, or even crash: it measures the same as the brown one, that is still the first.
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL12.GL_TEXTURE_BASE_LEVEL, levels);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR_MIPMAP_LINEAR);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
        if (sharpness > 1) GL11.glTexParameterf(GL11.GL_TEXTURE_2D, 0x84FE, sharpness);
    }

    private void room(int level, int width, int height) {
        GL11.glTexImage2D(GL11.GL_TEXTURE_2D, level, GL11.GL_RGBA8, width, height, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, (ByteBuffer) null);
        bytes += width * 4L * height;
    }

    private static void put(int level, int row, int width, int rows, ByteBuffer piece, int at) {
        layout();
        piece.limit(at + width * rows * 4).position(at);
        GL11.glTexSubImage2D(GL11.GL_TEXTURE_2D, level, 0, row, width, rows, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, piece);
        piece.clear();
    }

    /** The numbers come one after another: the game may have left something else. */
    static void layout() {
        if (GLContext.getCapabilities().OpenGL21) GL15.glBindBuffer(GL21.GL_PIXEL_UNPACK_BUFFER, 0);
        GL11.glPixelStorei(GL11.GL_UNPACK_ROW_LENGTH, 0);
        GL11.glPixelStorei(GL11.GL_UNPACK_SKIP_PIXELS, 0);
        GL11.glPixelStorei(GL11.GL_UNPACK_SKIP_ROWS, 0);
        GL11.glPixelStorei(GL11.GL_UNPACK_ALIGNMENT, 4);
    }

    /** That level is there: from now on nothing blurrier is used. */
    private void complete(int level) {
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL12.GL_TEXTURE_BASE_LEVEL, level);
        finest = level;
    }
}
