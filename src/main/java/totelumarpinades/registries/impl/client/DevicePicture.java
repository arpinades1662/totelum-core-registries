//? if >=26.2 {
/*package totelumarpinades.registries.impl.client;

import com.mojang.blaze3d.systems.RenderSystem;
import org.apache.logging.log4j.LogManager;
import org.lwjgl.system.MemoryUtil;
import totelumarpinades.registries.internal.Backstage;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.OptionalDouble;

//? if >=26.3 {
/^import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.device.DeviceType;
import com.mojang.renderpearl.api.textures.AddressMode;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
^///?} else {
import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.systems.DeviceType;
import com.mojang.blaze3d.textures.AddressMode;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
//?}

// The same as Picture, with what the game offers: from 26.2 on it may be drawing without OpenGL. Nothing is compressed there,
// so it takes four times the memory. A texture cannot grow either: when it is wanted sharper, another one takes its place.
final class DevicePicture implements Backstage.Job {
    // At most, bytes that each piece sends in a frame.
    private static final int PIECE = 1 << 19;
    // Longest side of the first level that is worth seeing.
    private static final int FIRST = 512;
    private static GpuSampler sampler;
    private static GpuTexture plain;
    private static GpuTextureView plainView;
    private static int changes;

    private final String name;
    private final Picture.Source source;
    private final int most;
    private volatile long wanted = System.nanoTime();
    private volatile boolean dropped;
    private volatile int goal;
    private volatile boolean missing;
    // Only the thread that draws touches these.
    private boolean busy;
    private boolean whole;
    private GpuTexture texture;
    private GpuTextureView view;
    private int side;
    private int shown;
    private long bytes;

    // most: longest side, or 0 for what suits this graphics card.
    DevicePicture(String name, Picture.Source source, int most) {
        this.name = name;
        this.source = source;
        this.most = most > 0 ? most : memory() >= 5500 ? 4096 : 2048;
    }

    // Of the graphics card, in megabytes. The game does not say it: a guess.
    static int memory() {
        return RenderSystem.getDevice().getDeviceInfo().type() == DeviceType.DISCRETE ? 6000 : 3000;
    }

    // Hair stays sharp when it is seen from the side.
    static GpuSampler sampler() {
        if (sampler == null) {
            int best = Math.min(8, RenderSystem.getDevice().getDeviceInfo().limits().maxAnisotropy());
            sampler = RenderSystem.getDevice().createSampler(AddressMode.REPEAT, AddressMode.REPEAT, FilterMode.LINEAR, FilterMode.LINEAR, Math.max(1, best), OptionalDouble.empty());
        }
        return sampler;
    }

    // How many times one of them has begun to look different.
    static int changes() {
        return changes;
    }

    GpuTexture texture() {
        return texture == null ? plain() : texture;
    }

    GpuTextureView view() {
        if (view != null) return view;
        if (plainView == null) plainView = RenderSystem.getDevice().createTextureView(plain());
        return plainView;
    }

    // A middle color, until there is something to see.
    private static GpuTexture plain() {
        if (plain == null) {
            plain = RenderSystem.getDevice().createTexture(() -> "totelumregistries:plain", GpuTexture.USAGE_COPY_DST | GpuTexture.USAGE_TEXTURE_BINDING, GpuFormat.RGBA8_UNORM, 1, 1, 1, 1);
            ByteBuffer color = ByteBuffer.allocateDirect(4).put(new byte[]{120, 96, 68, -1}).flip();
            RenderSystem.getDevice().createCommandEncoder().writeToTexture(plain, color, 0, 0, 0, 0, 1, 1);
        }
        return plain;
    }

    boolean seen() {
        return whole || shown >= FIRST;
    }

    int side() {
        return side;
    }

    boolean missing() {
        return missing;
    }

    long bytes() {
        return bytes;
    }

    void want(int side) {
        wanted = System.nanoTime();
        if (busy || missing || whole || side <= this.side) return;
        start(side);
    }

    boolean shrink() {
        if (busy || side / 2 < FIRST) return false;
        // The smaller one is on its way.
        side /= 2;
        bytes /= 4;
        whole = false;
        start(side);
        return true;
    }

    private void start(int side) {
        busy = true;
        goal = side;
        Backstage.start(this);
    }

    @Override
    public long wanted() {
        return wanted;
    }

    void drop() {
        dropped = true;
        if (view != null) view.close();
        if (texture != null) texture.close();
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
            send(l, l.atLeast(Math.max(goal, FIRST)));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // finest: the largest one that is wanted now, which is the 0 of the texture.
    private void send(Levels l, int finest) throws InterruptedException {
        GpuTexture[] to = {null};
        // Here a side cannot be less than one pixel: a long image has fewer levels.
        int end = Math.min(l.count, finest + 32 - Integer.numberOfLeadingZeros(Math.min(l.wide(finest), l.tall(finest))));
        // The smallest ones, all together.
        int small = end - 1;
        while (small > finest && l.side(small - 1) <= 256) small--;
        int last = small;
        Backstage.onStage(() -> {
            if (dropped) return;
            to[0] = RenderSystem.getDevice().createTexture(() -> name, GpuTexture.USAGE_COPY_DST | GpuTexture.USAGE_TEXTURE_BINDING, GpuFormat.RGBA8_UNORM, l.wide(finest), l.tall(finest), 1, end - finest);
            for (int i = end - 1; i >= last; i--) put(to[0], l, i, finest, 0, l.tall(i));
            if (last == finest) show(to[0], l, last, finest, end);
        });
        for (int i = small - 1; i >= finest && !dropped; i--) {
            int level = i, all = l.tall(i), some = Math.max(1, PIECE / (l.wide(i) * 4));
            for (int y = 0; y < all && !dropped; y += some) {
                int from = y, now = Math.min(some, all - y);
                Backstage.onStage(() -> {
                    if (dropped) return;
                    put(to[0], l, level, finest, from, now);
                    if (from + now == all && (level == finest || l.side(level) > shown)) show(to[0], l, level, finest, end);
                });
            }
        }
        Backstage.onStage(() -> {
            busy = false;
            if (dropped && to[0] != null && to[0] != texture) to[0].close();
        });
    }

    // ------------------------------------------- in the thread that draws

    private static void put(GpuTexture to, Levels l, int level, int finest, int from, int rows) {
        int row = l.wide(level) * 4;
        ByteBuffer piece = MemoryUtil.memByteBuffer(l.at[level] + from * (long) row, rows * row);
        RenderSystem.getDevice().createCommandEncoder().writeToTexture(to, piece, level - finest, 0, 0, from, l.wide(level), rows);
    }

    // From that level on it is all there.
    private void show(GpuTexture next, Levels l, int level, int finest, int end) {
        GpuTexture before = texture;
        if (view != null) view.close();
        view = RenderSystem.getDevice().createTextureView(next, level - finest, end - level);
        texture = next;
        if (before != null && before != next) before.close();
        side = shown = l.side(level);
        whole = level == l.first;
        changes++;
        bytes = l.wide(finest) * (long) l.tall(finest) * 16 / 3;
    }
}
*///?}
