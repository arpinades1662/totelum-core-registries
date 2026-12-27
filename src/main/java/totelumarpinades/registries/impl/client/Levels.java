package totelumarpinades.registries.impl.client;

import org.lwjgl.stb.STBImage;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;

/** An image that has just been read, with all its smaller versions, one byte per channel. In any thread. */
final class Levels implements AutoCloseable {
    /** Where each one is, from the whole image to a single pixel. */
    final long[] at = new long[16];
    final int width;
    final int height;
    final int count;
    /** The largest one that is not longer than the limit. */
    final int first;
    /** It has transparency. */
    final boolean clear;

    /** @param most the limit of its longest side */
    Levels(InputStream from, int most) throws IOException {
        byte[] raw = all(from);
        ByteBuffer packed = MemoryUtil.memAlloc(raw.length);
        try (MemoryStack s = MemoryStack.stackPush()) {
            packed.put(raw).flip();
            IntBuffer w = s.mallocInt(1), h = s.mallocInt(1), n = s.mallocInt(1);
            ByteBuffer image = STBImage.stbi_load_from_memory(packed, w, h, n, 4);
            if (image == null) throw new IOException(STBImage.stbi_failure_reason());
            at[0] = MemoryUtil.memAddress(image);
            width = w.get(0);
            height = h.get(0);
            clear = n.get(0) == 2 || n.get(0) == 4;
        } finally {
            MemoryUtil.memFree(packed);
        }
        count = 32 - Integer.numberOfLeadingZeros(Math.max(width, height));
        int first = 0;
        for (int i = 1; i < count; i++) {
            at[i] = MemoryUtil.nmemAllocChecked(wide(i) * (long) tall(i) * 4);
            Blocks.half(at[i - 1], wide(i - 1), tall(i - 1), at[i]);
            if (side(i - 1) > most) first = i;
        }
        this.first = first;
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

    private static byte[] all(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream(1 << 20);
        byte[] part = new byte[1 << 16];
        for (int n; (n = in.read(part)) > 0; ) out.write(part, 0, n);
        return out.toByteArray();
    }

    @Override
    public void close() {
        STBImage.nstbi_image_free(at[0]);
        for (int i = 1; i < count; i++) MemoryUtil.nmemFree(at[i]);
    }
}
