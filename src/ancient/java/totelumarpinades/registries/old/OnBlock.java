//? if <1.11.2 {
package totelumarpinades.registries.old;

import net.minecraft.block.Block;
import net.minecraft.util.ResourceLocation;
//? if <1.8 {
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
//?}

public final class OnBlock {
    private OnBlock() {
    }

    public static void setDefaultSlipperiness(Block block, float slipperiness) {
        block.slipperiness = slipperiness;
    }

    //? if <1.9 {
    public static ResourceLocation getRegistryName(Block block) {
        Object name = Block.REGISTRY.getNameForObject(block);
        return name == null ? null : new ResourceLocation(name.toString());
    }
    //?}

    //? if <1.8 {
    public static IBlockState getDefaultState(Block block) {
        return States.usual(block);
    }

    public static IBlockState getStateFromMeta(Block block, int meta) {
        return States.of(block, meta);
    }

    public static int getMetaFromState(Block block, IBlockState state) {
        return States.meta(state);
    }

    public static int getStateId(IBlockState state) {
        return Block.getIdFromBlock(state.getBlock()) | States.meta(state) << 12;
    }

    /** It changes the one that it is given. */
    public static Vec3d modifyAcceleration(Block block, World world, BlockPos at, Entity who, Vec3d way) {
        block.modifyEntityVelocity(world, at.getX(), at.getY(), at.getZ(), who, way);
        return way;
    }

    public static boolean isPassable(Block block, IBlockAccess world, BlockPos at) {
        return block.isPassable(world, at.getX(), at.getY(), at.getZ());
    }
    //?}
}
//?}
