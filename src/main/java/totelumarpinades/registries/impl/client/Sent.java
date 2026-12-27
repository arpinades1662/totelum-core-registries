package totelumarpinades.registries.impl.client;

import org.lwjgl.system.MemoryUtil;
import totelumarpinades.registries.api.client.SkinnedMesh;
import totelumarpinades.registries.internal.Backstage;
import totelumarpinades.registries.internal.MeshBytes;

import java.lang.ref.ReferenceQueue;
import java.lang.ref.WeakReference;
import java.nio.ByteBuffer;
import java.util.HashSet;
import java.util.Set;

/** A mesh in the graphics card, or on its way there. When nobody has the mesh any more, it leaves the card. */
abstract class Sent extends WeakReference<SkinnedMesh> {
    private static final ReferenceQueue<SkinnedMesh> GONE = new ReferenceQueue<>();
    private static final Set<Sent> KEPT = new HashSet<>();

    /** Corners of its triangles, and whether each one takes two bytes and not four. */
    int count;
    boolean small;
    private boolean asked;
    private boolean there;

    Sent(SkinnedMesh mesh) {
        super(mesh, GONE);
        mesh.handle = this;
    }

    /** In the thread that draws. What is given only lasts until it ends. */
    protected abstract void send(ByteBuffer points, ByteBuffer corners);

    protected abstract void free();

    /** Whether it is there. If not, it starts to go, without stopping the game. */
    final boolean ready(SkinnedMesh mesh) {
        if (there || asked) return there;
        asked = true;
        long now = System.nanoTime();
        Backstage.start(new Backstage.Job() {
            @Override
            public long wanted() {
                return now;
            }

            @Override
            public void run() {
                Packed p = new Packed(mesh);
                try {
                    Backstage.onStage(() -> take(p));
                    p.free();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        });
        return false;
    }

    /** It goes at once, if nobody asked before whether it was ready. */
    final void now(SkinnedMesh mesh) {
        if (there) return;
        Packed p = new Packed(mesh);
        take(p);
        p.free();
    }

    private void take(Packed p) {
        if (there) return;
        count = p.count;
        small = p.small;
        send(p.points, p.corners);
        there = true;
        KEPT.add(this);
    }

    /** Takes away the ones that nobody has. In the thread that draws. */
    static void tidy() {
        for (Sent s; (s = (Sent) GONE.poll()) != null; ) if (KEPT.remove(s)) s.free();
    }

    /** A mesh as the graphics card wants it. */
    private static final class Packed {
        final ByteBuffer points;
        final ByteBuffer corners;
        final boolean small;
        final int count;

        /** In any thread. */
        Packed(SkinnedMesh m) {
            points = MemoryUtil.memAlloc(MeshBytes.points(m));
            MeshBytes.points(m, points);
            points.flip();
            small = MeshBytes.small(m);
            // Vulkan only takes them in fours of bytes.
            corners = MemoryUtil.memCalloc(MeshBytes.corners(m) + 3 & ~3);
            count = MeshBytes.corners(m, corners);
            corners.flip().limit(corners.limit() + 3 & ~3);
        }

        void free() {
            MemoryUtil.memFree(points);
            MemoryUtil.memFree(corners);
        }
    }
}
