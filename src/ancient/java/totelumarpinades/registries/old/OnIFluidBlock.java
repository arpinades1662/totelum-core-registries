//? if <1.8 {
package totelumarpinades.registries.old;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fluids.IFluidBlock;

public final class OnIFluidBlock {
    private OnIFluidBlock() {
    }

    public static float getFilledPercentage(IFluidBlock block, World world, BlockPos at) {
        return block.getFilledPercentage(world, at.getX(), at.getY(), at.getZ());
    }
}
//?}
