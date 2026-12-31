//? if <1.8 {
package totelumarpinades.registries.old;

import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;

public final class OnIBlockAccess {
    private OnIBlockAccess() {
    }

    public static IBlockState getBlockState(IBlockAccess world, BlockPos at) {
        return States.of(world.getBlock(at.getX(), at.getY(), at.getZ()), world.getBlockMetadata(at.getX(), at.getY(), at.getZ()));
    }
}
//?}
