//? if <1.8 {
package totelumarpinades.registries.old;

import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.event.world.BlockEvent;

public final class OnBlockEvent {
    private OnBlockEvent() {
    }

    public static BlockPos getPos(BlockEvent e) {
        return new BlockPos(e.x, e.y, e.z);
    }

    public static IBlockState getState(BlockEvent e) {
        return States.of(e.block, e.blockMetadata);
    }
}
//?}
