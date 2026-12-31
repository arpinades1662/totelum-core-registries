//? if >=1.15 {
package totelumarpinades.registries.impl.client;

import com.mojang.blaze3d.vertex.PoseStack;
import totelumarpinades.registries.internal.Bending;

//? if <1.19.3 {
/*import com.mojang.math.Matrix4f;
import java.nio.FloatBuffer;
*///?} else {
import org.joml.Matrix4f;
//?}

/** The matrices of the game as plain numbers, by columns: in 1.19.3 it changed the library that they come from. */
final class Poses {
    private Poses() {
    }

    /** The place of something, as {@link Bending} wants it. */
    static float[] read(PoseStack.Pose pose, float[] out) {
        read(pose.pose(), out, 0);
        //? if >=1.19.3 {
        pose.normal().get(out, 16);
        //?} else {
        /*// The one of the normals cannot be read in all of these versions. It is the same without what it moves and what it grows.
        float size = size(out);
        for (int i = 0; i < 9; i++) out[16 + i] = out[i / 3 * 4 + i % 3] / size;
        *///?}
        return out;
    }

    static void read(Matrix4f m, float[] out, int at) {
        //? if >=1.19.3 {
        m.get(out, at);
        //?} else {
        /*float[] own = at == 0 ? out : new float[16];
        m.store(FloatBuffer.wrap(own));
        if (at != 0) System.arraycopy(own, 0, out, at, 16);
        *///?}
    }

    /** How many times bigger things are drawn there. */
    static float size(float[] m) {
        return (float) Math.sqrt(m[0] * m[0] + m[1] * m[1] + m[2] * m[2]);
    }

    static float[] room() {
        return new float[Bending.PLACE];
    }
}
//?}
