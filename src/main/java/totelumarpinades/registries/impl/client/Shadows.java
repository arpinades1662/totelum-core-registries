package totelumarpinades.registries.impl.client;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;
import totelumarpinades.registries.api.client.CreatureView;
import totelumarpinades.registries.internal.Ovals;

/** The blocks that {@link Ovals} fall on. */
final class Shadows implements Ovals.Ground {
    private final Level level;
    private final BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();

    Shadows(CreatureView v) {
        level = (Level) v.world.raw();
    }

    static float strength(float distance) {
        //? if >=1.19 {
        return Ovals.strength(distance, Minecraft.getInstance().options.entityShadows().get());
        //?} else {
        /*return Ovals.strength(distance, Minecraft.getInstance().options.entityShadows);
        *///?}
    }

    @Override
    public boolean solid(int x, int y, int z, double[] box) {
        at.set(x, y, z);
        BlockState under = level.getBlockState(at);
        if (under.isAir() || under.getRenderShape() == RenderShape.INVISIBLE) return false;
        VoxelShape shape = under.getCollisionShape(level, at);
        if (shape.isEmpty()) return false;
        box[0] = shape.min(Direction.Axis.X);
        box[1] = shape.max(Direction.Axis.X);
        box[2] = shape.min(Direction.Axis.Z);
        box[3] = shape.max(Direction.Axis.Z);
        box[4] = shape.max(Direction.Axis.Y);
        return true;
    }

    @Override
    public int light(int x, int y, int z) {
        return level.getMaxLocalRawBrightness(at.set(x, y, z));
    }
}
