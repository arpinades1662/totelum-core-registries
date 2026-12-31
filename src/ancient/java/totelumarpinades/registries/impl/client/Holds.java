//? if <1.8 {
package totelumarpinades.registries.impl.client;

import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;

/** How an item is held: what 1.9 says of it, from where 1.7.10 leaves its hand. First undoes what this one has turned, and then does what that one would. */
final class Holds {
    private static final float[] TO_CORNER = Mats.move(-0.5f, -0.5f, -0.5f), TO_CENTER = Mats.move(0.5f, 0.5f, 0.5f);
    /** From the hand of a body, that points down, to where 1.9 begins to count. */
    private static final float[] HAND = Mats.times(Mats.move(0.0625f, -0.4375f, -0.0625f), Mats.turn(-90, 1, 0, 0), Mats.turn(180, 0, 1, 0), Mats.move(0.0625f, 0.125f, -0.625f));

    private Holds() {
    }

    static float[] firstPerson(JsonModel m) {
        return Mats.times(TO_CENTER, Mats.scale(2.5f, 2.5f, 2.5f), Mats.turn(-45, 0, 1, 0), m.stand(JsonModel.FIRST), TO_CORNER);
    }

    static float[] head(JsonModel m) {
        return Mats.times(TO_CENTER, Mats.turn(-90, 0, 1, 0), m.stand(JsonModel.HEAD), TO_CORNER);
    }

    /** The players hold as a block all that says so; the rest of the bodies, only the blocks. */
    static float[] thirdPerson(JsonModel m, Item item, Object who) {
        float[] undo;
        if (who instanceof EntityPlayer || item instanceof ItemBlock) {
            undo = Mats.times(Mats.scale(-1 / 0.375f, -1 / 0.375f, 1 / 0.375f), Mats.turn(-45, 0, 1, 0), Mats.turn(-20, 1, 0, 0), Mats.move(0, -0.1875f, 0.3125f));
        } else if (item.isFull3D()) {
            undo = Mats.times(Mats.turn(-45, 0, 1, 0), Mats.turn(100, 1, 0, 0), Mats.scale(1.6f, -1.6f, 1.6f), Mats.move(who instanceof EntitySkeleton ? -0.09375f : 0, -0.1875f, 0),
                    Mats.move(0, 0.125f, 0), Mats.turn(item.shouldRotateAroundWhenRendering() ? -180 : 0, 0, 0, 1));
        } else {
            undo = Mats.times(Mats.turn(-20, 0, 0, 1), Mats.turn(90, 1, 0, 0), Mats.turn(-60, 0, 0, 1), Mats.scale(1 / 0.375f, 1 / 0.375f, 1 / 0.375f), Mats.move(-0.25f, -0.1875f, 0.1875f));
        }
        return Mats.times(TO_CENTER, undo, HAND, m.stand(JsonModel.THIRD), TO_CORNER);
    }

    /** In points of the screen. */
    static float[] screen(JsonModel m) {
        return Mats.times(Mats.move(8, 8, 100), Mats.scale(16, -16, 16), m.stand(JsonModel.GUI), TO_CORNER);
    }

    /** The later versions put the small ones nearer to the ground. */
    static float[] ground(JsonModel m, Item item) {
        float[] to = m.stand(JsonModel.GROUND);
        float big = item instanceof ItemBlock ? size(((ItemBlock) item).block.getRenderType()) : 2;
        return Mats.times(Mats.scale(big, big, big), Mats.move(0, 0.25f * (float) Math.sqrt(to[4] * to[4] + to[5] * to[5] + to[6] * to[6]), 0), to, TO_CORNER);
    }

    private static float size(int type) {
        return type == 1 || type == 19 || type == 12 || type == 2 ? 2 : 4;
    }

    /** The game has already gone to its place on the wall, with its turn. */
    static float[] frame(JsonModel m, EntityItemFrame frame) {
        int turn = frame.getRotation();
        float[][] moved = {{0, 0}, {-0.16f, -0.16f}, {0, -0.32f}, {0.16f, -0.16f}};
        float[] there = turn >= 0 && turn < 4 ? moved[turn] : moved[0];
        // Seen from this side the wall is behind: the later versions look at it from the other.
        return Mats.times(Mats.move(-there[0], -there[1], 0), Mats.turn(90 * turn, 0, 0, 1), Mats.move(0, 0.18f, 0), Mats.turn(-90 * turn, 0, 0, 1),
                Mats.scale(0.5f, 0.5f, 0.5f), Mats.turn(180, 0, 1, 0), m.stand(JsonModel.FIXED), TO_CORNER);
    }
}
//?}
