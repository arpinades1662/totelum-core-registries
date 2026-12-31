//? if >=1.9 <1.11.2 {
package totelumarpinades.registries.old;

import net.minecraft.block.Block;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockPane;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.BlockWall;
import net.minecraft.block.state.IBlockProperties;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.List;

public final class OnIBlockProperties {
    private OnIBlockProperties() {
    }

    // "Alone" is not to look at the blocks beside it, which here cannot be asked for: those that would do it are a whole block.
    public static void addCollisionBoxToList(IBlockProperties state, World world, BlockPos at, AxisAlignedBB where, List<AxisAlignedBB> to, Entity who, boolean alone) {
        Block b = ((IBlockState) state).getBlock();
        boolean tall = b instanceof BlockFence || b instanceof BlockWall;
        if (alone && (tall || b instanceof BlockPane || b instanceof BlockStairs)) {
            AxisAlignedBB box = new AxisAlignedBB(at.getX(), at.getY(), at.getZ(), at.getX() + 1, at.getY() + (tall ? 1.5 : 1), at.getZ() + 1);
            if (box.intersects(where)) to.add(box);
            return;
        }
        state.addCollisionBoxToList(world, at, where, to, who);
    }
}
//?}
