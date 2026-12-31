//? if >=1.8 <1.9 {
package totelumarpinades.registries.impl.client;

import net.minecraft.client.renderer.block.model.ItemCameraTransforms.TransformType;
import net.minecraft.item.ItemStack;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

import javax.vecmath.Matrix4f;
import java.nio.FloatBuffer;

/** How an item is held: what 1.9 says of it, from where 1.8 leaves its hand. */
final class Stands {
    private static final float[] HALF = Mats.scale(0.5f, 0.5f, 0.5f), TWICE = Mats.scale(2, 2, 2);

    private Stands() {
    }

    /**
     * @param solid   if the game takes it for a block, and not for something flat
     * @param special if it is drawn by code: the game turns it round before
     */
    static Matrix4f matrix(JsonModel m, TransformType from, boolean solid, boolean special) {
        float[] r = place(m, from, solid);
        // The game makes it half as big after this one.
        r = special ? Mats.times(r, Mats.turn(180, 0, 1, 0), TWICE) : Mats.times(r, TWICE);
        Matrix4f to = new Matrix4f();
        for (int c = 0; c < 4; c++) for (int w = 0; w < 4; w++) to.setElement(w, c, r[c * 4 + w]);
        return to;
    }

    private static float[] place(JsonModel m, TransformType from, boolean solid) {
        switch (from) {
            case FIRST_PERSON: return Mats.times(Mats.scale(1.25f, 1.25f, 1.25f), Mats.turn(-45, 0, 1, 0), m.stand(JsonModel.FIRST));
            case THIRD_PERSON:
                return Mats.times(HALF, Mats.move(0.0625f, -0.4375f, -0.0625f), Mats.turn(-90, 1, 0, 0), Mats.turn(180, 0, 1, 0), Mats.move(0.0625f, 0.125f, -0.625f), m.stand(JsonModel.THIRD));
            case HEAD: return Mats.times(HALF, m.stand(JsonModel.HEAD));
            case GUI:
                if (!solid) return Mats.times(HALF, m.stand(JsonModel.GUI));
                return Mats.times(Mats.turn(135, 0, 1, 0), Mats.turn(-30, 1, 0, 0), Mats.scale(0.8f, 0.8f, 0.8f), m.stand(JsonModel.GUI));
            //? if >=1.8.8 {
            case GROUND: return solid ? Mats.times(TWICE, m.stand(JsonModel.GROUND)) : m.stand(JsonModel.GROUND);
            case FIXED: return fixed(m, solid);
            default: return Mats.one();
            //?} else {
            // Until 1.8.8 it does not say more: it is in a frame.
            default: return fixed(m, solid);
            //?}
        }
    }

    //? if =1.8 {
    static void ground(ItemStack stack) {
        JsonModel m = JsonModel.of(stack.getItem());
        if (m == null || !m.stands()) return;
        // It is already half as big, turned round and moved to its corner: that has to be undone and done again.
        FloatBuffer b = BufferUtils.createFloatBuffer(16);
        float[] to = m.stand(JsonModel.GROUND);
        // The later versions put the small ones nearer to the ground.
        b.put(Mats.times(Mats.move(0.5f, 0.5f, 0.5f), Mats.turn(180, 0, 1, 0), TWICE, TWICE, Mats.move(0, 0.25f * (to[5] - 1), 0), to, Mats.move(-0.5f, -0.5f, -0.5f))).flip();
        GL11.glMultMatrix(b);
    }
    //?}

    private static float[] fixed(JsonModel m, boolean solid) {
        // What is flat was already turned round, and made twice as big.
        return solid ? m.stand(JsonModel.FIXED) : Mats.times(Mats.turn(180, 0, 1, 0), HALF, m.stand(JsonModel.FIXED));
    }
}
//?}
