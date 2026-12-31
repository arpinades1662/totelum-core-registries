//? if <1.9 {
package totelumarpinades.registries.old;

import net.minecraft.block.Block;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockPane;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.BlockWall;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.List;

public final class OnIBlockState {
    private OnIBlockState() {
    }

    //? if >=1.8 {
    public static Material getMaterial(IBlockState s) {
        return s.getBlock().getMaterial();
    }

    public static EnumBlockRenderType getRenderType(IBlockState s) {
        switch (s.getBlock().getRenderType()) {
            case -1: return EnumBlockRenderType.INVISIBLE;
            case 1: return EnumBlockRenderType.LIQUID;
            case 2: return EnumBlockRenderType.ENTITYBLOCK_ANIMATED;
            default: return EnumBlockRenderType.MODEL;
        }
    }

    public static boolean isNormalCube(IBlockState s) {
        return s.getBlock().isNormalCube();
    }
    //?}

    // Later they are given from the corner of the block, and not from that of the world.
    public static AxisAlignedBB getCollisionBoundingBox(IBlockState s, World world, BlockPos at) {
        // The names of this one and of the one for the outline were the other way round.
        AxisAlignedBB box = s.getBlock()./*? if >=1.8 {*/getSelectedBoundingBox(world, at, s)/*?} else {*//*getCollisionBoundingBoxFromPool(world, at.getX(), at.getY(), at.getZ())*//*?}*/;
        return box == null ? null : box.offset(-at.getX(), -at.getY(), -at.getZ());
    }

    public static AxisAlignedBB getBoundingBox(IBlockState s, IBlockAccess world, BlockPos at) {
        Block b = s.getBlock();
        b.setBlockBoundsBasedOnState(world, /*? if >=1.8 {*/at/*?} else {*//*at.getX(), at.getY(), at.getZ()*//*?}*/);
        return new AxisAlignedBB(b.getBlockBoundsMinX(), b.getBlockBoundsMinY(), b.getBlockBoundsMinZ(), b.getBlockBoundsMaxX(), b.getBlockBoundsMaxY(), b.getBlockBoundsMaxZ());
    }

    // "Alone" is not to look at the blocks beside it, which here cannot be asked for: those that would do it are a whole block.
    public static void addCollisionBoxToList(IBlockState s, World world, BlockPos at, AxisAlignedBB where, List<AxisAlignedBB> to, Entity who, boolean alone) {
        Block b = s.getBlock();
        boolean tall = b instanceof BlockFence || b instanceof BlockWall;
        if (alone && (tall || b instanceof BlockPane || b instanceof BlockStairs)) {
            AxisAlignedBB box = new AxisAlignedBB(at.getX(), at.getY(), at.getZ(), at.getX() + 1, at.getY() + (tall ? 1.5 : 1), at.getZ() + 1);
            if (box.intersects(where)) to.add(box);
            return;
        }
        b.addCollisionBoxesToList(world, /*? if >=1.8 {*/at, s/*?} else {*//*at.getX(), at.getY(), at.getZ()*//*?}*/, where, to, who);
    }
}
//?}
