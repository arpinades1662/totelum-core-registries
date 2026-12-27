package totelumarpinades.registries.impl.client;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import totelumarpinades.registries.api.client.CreatureView;
import totelumarpinades.registries.internal.Ovals;

/** The blocks that {@link Ovals} fall on. */
final class Shadows implements Ovals.Ground {
    private final World world;
    private final BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();

    Shadows(CreatureView v) {
        world = (World) v.world.raw();
    }

    static float strength(float distance) {
        return Ovals.strength(distance, Minecraft.getMinecraft().gameSettings.entityShadows);
    }

    @Override
    public boolean solid(int x, int y, int z, double[] box) {
        at.setPos(x, y, z);
        IBlockState under = world.getBlockState(at);
        AxisAlignedBB shape = under.getRenderType() == EnumBlockRenderType.INVISIBLE ? null : under.getCollisionBoundingBox(world, at);
        if (shape == null) return false;
        box[0] = shape.minX;
        box[1] = shape.maxX;
        box[2] = shape.minZ;
        box[3] = shape.maxZ;
        box[4] = shape.maxY;
        return true;
    }

    @Override
    public int light(int x, int y, int z) {
        return world.getLightFromNeighbors(at.setPos(x, y, z));
    }
}
