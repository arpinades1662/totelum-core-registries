package totelumarpinades.registries.impl.client;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import totelumarpinades.registries.api.client.SkinnedMesh;
import totelumarpinades.registries.internal.Backstage;
import totelumarpinades.registries.internal.MeshBytes;

import java.lang.ref.ReferenceQueue;
import java.lang.ref.WeakReference;
import java.nio.ByteBuffer;
import java.util.HashSet;
import java.util.Set;

/** A mesh in the graphics card, or on its way there. When nobody has the mesh any more, it leaves the card. */
final class Sent extends WeakReference<SkinnedMesh> {
    private static final int STRIDE = MeshBytes.STRIDE;
    private static final ReferenceQueue<SkinnedMesh> GONE = new ReferenceQueue<>();
    private static final Set<Sent> KEPT = new HashSet<>();

    /** Its numbers and how to read them, for OpenGL. */
    int array;
    /** Corners of its triangles, and whether each one takes two bytes and not four. */
    int count;
    boolean small;
    private int points;
    private int corners;
    private boolean asked;
    private boolean there;

    private Sent(SkinnedMesh mesh) {
        super(mesh, GONE);
        mesh.handle = this;
    }

    static Sent of(SkinnedMesh mesh) {
        return mesh.handle instanceof Sent ? (Sent) mesh.handle : new Sent(mesh);
    }

    /** Whether it is there. If not, it starts to go, without stopping the game. */
    boolean ready(SkinnedMesh mesh) {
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
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        });
        return false;
    }

    /** It goes at once, if nobody asked before whether it was ready. */
    void now(SkinnedMesh mesh) {
        if (!there) take(new Packed(mesh));
    }

    /** In the thread that draws. */
    private void take(Packed p) {
        if (there) return;
        there = true;
        count = p.count;
        small = p.small;
        int before = GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING), buffer = GL11.glGetInteger(GL15.GL_ARRAY_BUFFER_BINDING);
        array = GL30.glGenVertexArrays();
        points = GL15.glGenBuffers();
        corners = GL15.glGenBuffers();
        GL30.glBindVertexArray(array);
        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, points);
        GL15.glBufferData(GL15.GL_ARRAY_BUFFER, p.points, GL15.GL_STATIC_DRAW);
        GL15.glBindBuffer(GL15.GL_ELEMENT_ARRAY_BUFFER, corners);
        GL15.glBufferData(GL15.GL_ELEMENT_ARRAY_BUFFER, p.corners, GL15.GL_STATIC_DRAW);
        // In the order of the names of the program.
        GL20.glVertexAttribPointer(0, 3, GL11.GL_FLOAT, false, STRIDE, 0);
        GL20.glVertexAttribPointer(1, 4, GL11.GL_BYTE, true, STRIDE, 12);
        GL20.glVertexAttribPointer(2, 2, GL11.GL_UNSIGNED_SHORT, true, STRIDE, 16);
        GL20.glVertexAttribPointer(3, 4, GL11.GL_UNSIGNED_BYTE, true, STRIDE, 20);
        GL30.glVertexAttribIPointer(4, 4, GL11.GL_UNSIGNED_BYTE, STRIDE, 24);
        GL20.glVertexAttribPointer(5, 4, GL11.GL_UNSIGNED_BYTE, true, STRIDE, 28);
        GL20.glVertexAttribPointer(6, 4, GL11.GL_BYTE, true, STRIDE, 32);
        for (int i = 0; i < SkinProgram.IN.length; i++) GL20.glEnableVertexAttribArray(i);
        // The game draws straight from its memory: with a buffer of the graphics card left here it would crash.
        GL30.glBindVertexArray(before);
        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, buffer);
        KEPT.add(this);
    }

    /** Takes away the ones that nobody has. In the thread that draws. */
    static void tidy() {
        for (Sent s; (s = (Sent) GONE.poll()) != null; ) if (KEPT.remove(s)) s.free();
    }

    private void free() {
        GL30.glDeleteVertexArrays(array);
        GL15.glDeleteBuffers(points);
        GL15.glDeleteBuffers(corners);
    }

    /** A mesh as the graphics card wants it. */
    private static final class Packed {
        final ByteBuffer points;
        final ByteBuffer corners;
        final boolean small;
        final int count;

        /** In any thread. */
        Packed(SkinnedMesh m) {
            points = BufferUtils.createByteBuffer(MeshBytes.points(m));
            MeshBytes.points(m, points);
            points.flip();
            small = MeshBytes.small(m);
            corners = BufferUtils.createByteBuffer(MeshBytes.corners(m));
            count = MeshBytes.corners(m, corners);
            corners.flip();
        }
    }
}
