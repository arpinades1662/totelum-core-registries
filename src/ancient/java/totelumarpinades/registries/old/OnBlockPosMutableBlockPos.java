//? if >=1.8 <1.9.4 {
package totelumarpinades.registries.old;

import net.minecraft.entity.Entity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;

import java.lang.reflect.Constructor;

public final class OnBlockPosMutableBlockPos {
    private OnBlockPosMutableBlockPos() {
    }

    //? if <1.8.8 {
    // Only the game itself could make them.
    private static final Constructor<BlockPos.MutableBlockPos> NEW;

    static {
        try {
            NEW = BlockPos.MutableBlockPos.class.getDeclaredConstructor(int.class, int.class, int.class);
            NEW.setAccessible(true);
        } catch (NoSuchMethodException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    public static BlockPos.MutableBlockPos make() {
        return make(0, 0, 0);
    }

    public static BlockPos.MutableBlockPos make(int x, int y, int z) {
        try {
            return NEW.newInstance(x, y, z);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    public static BlockPos.MutableBlockPos setPos(BlockPos.MutableBlockPos p, int x, int y, int z) {
        p.x = x;
        p.y = y;
        p.z = z;
        return p;
    }
    //?}
    //? if <1.9 {
    public static BlockPos.MutableBlockPos make(BlockPos from) {
        return /*? if >=1.8.8 {*/new BlockPos.MutableBlockPos/*?} else {*//*make*//*?}*/(from.getX(), from.getY(), from.getZ());
    }

    //?}
    public static BlockPos.MutableBlockPos setPos(BlockPos.MutableBlockPos p, Entity e) {
        return /*? if >=1.8.8 {*/p.setPos(/*?} else {*//*setPos(p, *//*?}*/(int) Math.floor(e.posX), (int) Math.floor(e.posY), (int) Math.floor(e.posZ));
    }

    public static BlockPos.MutableBlockPos move(BlockPos.MutableBlockPos p, EnumFacing to) {
        return /*? if >=1.8.8 {*/p.setPos(/*?} else {*//*setPos(p, *//*?}*/p.getX() + to.getXOffset(), p.getY() + to.getYOffset(), p.getZ() + to.getZOffset());
    }
}
//?}
