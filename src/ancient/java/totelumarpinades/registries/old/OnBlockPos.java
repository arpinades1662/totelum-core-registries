//? if >=1.8 <1.9 {
package totelumarpinades.registries.old;

import net.minecraft.util.math.BlockPos;

public final class OnBlockPos {
    private OnBlockPos() {
    }

    public static BlockPos toImmutable(BlockPos p) {
        return new BlockPos(p.getX(), p.getY(), p.getZ());
    }
}
//?}
