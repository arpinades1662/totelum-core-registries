//? if <1.9 {
package totelumarpinades.registries.old.ways;

import net.minecraft.block.Block;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockFenceGate;
import net.minecraft.block.BlockRailBase;
import net.minecraft.block.BlockTrapDoor;
import net.minecraft.block.BlockWall;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLiving;
import net.minecraft.init.Blocks;
import net.minecraft.pathfinding.PathNodeType;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;

import java.util.HashMap;
import java.util.Map;

/** How the land is looked at since 1.9: until then the game only knew what was passable. */
public abstract class WalkNodeProcessor {
    protected IBlockAccess blockaccess;
    protected EntityLiving entity;
    protected int entitySizeX;
    protected int entitySizeY;
    protected int entitySizeZ;
    private final Map<Long, PathPoint> points = new HashMap<>();
    private boolean enters;

    public void init(IBlockAccess land, EntityLiving who) {
        blockaccess = land;
        entity = who;
        entitySizeX = entitySizeZ = (int) Math.floor(who.width + 1);
        entitySizeY = (int) Math.floor(who.height + 1);
        points.clear();
    }

    public void postProcess() {
        blockaccess = null;
        entity = null;
    }

    public void setCanEnterDoors(boolean value) {
        enters = value;
    }

    public boolean getCanEnterDoors() {
        return enters;
    }

    public boolean getCanOpenDoors() {
        return false;
    }

    protected PathPoint openPoint(int x, int y, int z) {
        return points.computeIfAbsent((x & 0x3FFFFFFL) << 38 | (z & 0x3FFFFFFL) << 12 | y & 0xFFF, k -> new PathPoint(x, y, z));
    }

    public abstract int findPathOptions(PathPoint[] out, PathPoint at, PathPoint goal, float range);

    /** What the whole body would find there. */
    public abstract PathNodeType getPathNodeType(IBlockAccess world, int x, int y, int z, EntityLiving who, int wide, int high, int deep, boolean opens, boolean enters);

    private boolean fits(int x, int y, int z) {
        return entity.getPathPriority(getPathNodeType(blockaccess, x, y, z, entity, entitySizeX, entitySizeY, entitySizeZ, getCanOpenDoors(), getCanEnterDoors())) >= 0;
    }

    /** Where it stands; if it is in the air, the ground under it. */
    public PathPoint getStart() {
        BlockPos in = new BlockPos(entity);
        AxisAlignedBB box = entity.getEntityBoundingBox();
        int y = (int) Math.floor(box.minY + 0.5);
        if (!entity.onGround) {
            y = in.getY();
            while (y > 0 && clear(blockaccess, new BlockPos(in.getX(), y, in.getZ()))) y--;
            y++;
        }
        if (!fits(in.getX(), y, in.getZ())) {
            // Only one of its corners may be on something.
            for (int i = 0; i < 4; i++) {
                int x = (int) Math.floor(i < 2 ? box.minX : box.maxX), z = (int) Math.floor(i % 2 == 0 ? box.minZ : box.maxZ);
                if (fits(x, y, z)) return openPoint(x, y, z);
            }
        }
        return openPoint(in.getX(), y, in.getZ());
    }

    private static boolean clear(IBlockAccess world, BlockPos at) {
        IBlockState s = world.getBlockState(at);
        return s.getMaterial() == Material.AIR || s.getBlock().isPassable(world, at);
    }

    public static PathNodeType getPathNodeType(IBlockAccess world, int x, int y, int z) {
        PathNodeType here = alone(world, x, y, z);
        if (here == PathNodeType.OPEN && y >= 1) {
            switch (alone(world, x, y - 1, z)) {
                case OPEN:
                case WALKABLE:
                case WATER:
                case LAVA: break;
                case DAMAGE_FIRE: return PathNodeType.DAMAGE_FIRE;
                case DAMAGE_CACTUS: return PathNodeType.DAMAGE_CACTUS;
                default: here = PathNodeType.WALKABLE;
            }
        }
        if (here != PathNodeType.WALKABLE) return here;
        for (int i = -1; i <= 1; i++) for (int k = -1; k <= 1; k++) {
            Block beside = i == 0 && k == 0 ? null : world.getBlockState(new BlockPos(x + i, y, z + k)).getBlock();
            if (beside == Blocks.CACTUS) here = PathNodeType.DANGER_CACTUS;
            else if (beside == Blocks.FIRE) here = PathNodeType.DANGER_FIRE;
        }
        return here;
    }

    /** Without looking at what is around it. */
    private static PathNodeType alone(IBlockAccess world, int x, int y, int z) {
        BlockPos at = new BlockPos(x, y, z);
        IBlockState s = world.getBlockState(at);
        Block b = s.getBlock();
        Material m = s.getMaterial();
        if (m == Material.AIR) return PathNodeType.OPEN;
        if (b instanceof BlockTrapDoor || b == Blocks.WATERLILY) return PathNodeType.TRAPDOOR;
        if (b == Blocks.FIRE) return PathNodeType.DAMAGE_FIRE;
        if (b == Blocks.CACTUS) return PathNodeType.DAMAGE_CACTUS;
        if (b instanceof BlockDoor) {
            if (/*? if >=1.8 {*/BlockDoor.isOpen(world, at)/*?} else {*//*(((BlockDoor) b).getFullMetadata(world, x, y, z) & 4) != 0*//*?}*/) return PathNodeType.DOOR_OPEN;
            return m == Material.WOOD ? PathNodeType.DOOR_WOOD_CLOSED : PathNodeType.DOOR_IRON_CLOSED;
        }
        if (b instanceof BlockRailBase) return PathNodeType.RAIL;
        if (b instanceof BlockFence || b instanceof BlockWall) return PathNodeType.FENCE;
        if (b instanceof BlockFenceGate && !/*? if >=1.8 {*/s.getValue(BlockFenceGate.OPEN)/*?} else {*//*BlockFenceGate.isFenceGateOpen(b.getMetaFromState(s))*//*?}*/) return PathNodeType.FENCE;
        if (m == Material.WATER) return PathNodeType.WATER;
        if (m == Material.LAVA) return PathNodeType.LAVA;
        return b.isPassable(world, at) ? PathNodeType.OPEN : PathNodeType.BLOCKED;
    }
}
//?}
