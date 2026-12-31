package totelumarpinades.registries.impl;

//? if >=1.9.4 {
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
//?}
import net.minecraft.entity.EntityLiving;
//? if >=1.9 {
import net.minecraft.pathfinding.PathHeap;
//?}
import net.minecraft.pathfinding.PathNodeType;
//? if >=1.9 {
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.pathfinding.WalkNodeProcessor;
//?}
//? if <1.9 {
/*import totelumarpinades.registries.old.ways.PathHeap;
import totelumarpinades.registries.old.ways.PathPoint;
import totelumarpinades.registries.old.ways.WalkNodeProcessor;
*///?}
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.ChunkCache;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
//? if <1.8 {
/*import net.minecraftforge.fml.relauncher.ReflectionHelper;
*///?}

import java.util.EnumSet;

/**
 * Looks for ways as the later versions do. The search of 1.12.2 gives up after 200 places, hardly ever cuts a corner, has to
 * arrive at the very place it was told, and loads all the land around to look at it.
 */
final class Ways extends WalkNodeProcessor {
    private static final int PLACES = 768;

    /** The land around, as far as it is loaded: the rest is air. */
    private static final class Land extends ChunkCache {
        Land(World world, BlockPos center, int far) {
            super(world, /*? if >=1.8 {*/center, center/*?} else {*//*center.getX(), center.getY(), center.getZ(), center.getX(), center.getY(), center.getZ()*//*?}*/, 0);
            //? if >=1.8 {
            chunkX = center.getX() - far >> 4;
            chunkZ = center.getZ() - far >> 4;
            chunkArray = new Chunk[(center.getX() + far >> 4) - chunkX + 1][(center.getZ() + far >> 4) - chunkZ + 1];
            for (int i = 0; i < chunkArray.length; i++) {
                for (int j = 0; j < chunkArray[i].length; j++) chunkArray[i][j] = world.getChunkProvider().getLoadedChunk(chunkX + i, chunkZ + j);
            }
            //?} else {
            /*int x = center.getX() - far >> 4, z = center.getZ() - far >> 4;
            Chunk[][] around = new Chunk[(center.getX() + far >> 4) - x + 1][(center.getZ() + far >> 4) - z + 1];
            for (int i = 0; i < around.length; i++) {
                for (int j = 0; j < around[i].length; j++) around[i][j] = world.getChunkProvider().getLoadedChunk(x + i, z + j);
            }
            ReflectionHelper.setPrivateValue(ChunkCache.class, this, x, "chunkX", "field_72818_a");
            ReflectionHelper.setPrivateValue(ChunkCache.class, this, z, "chunkZ", "field_72816_b");
            ReflectionHelper.setPrivateValue(ChunkCache.class, this, around, "chunkArray", "field_72817_c");
            *///?}
        }
    }

    // A wide body asks for the same cells again and again.
    //? if >=1.9.4 {
    private final Long2ObjectOpenHashMap<PathNodeType> cells = new Long2ObjectOpenHashMap<>();
    private final Long2ObjectOpenHashMap<PathNodeType> bodies = new Long2ObjectOpenHashMap<>();
    //?} else {
    /*private final java.util.Map<Long, PathNodeType> cells = new java.util.HashMap<>(), bodies = new java.util.HashMap<>();
    *///?}

    /** @return x, y, z of each step, or null. The place has to be loaded. */
    static double[] find(EntityLiving who, double x, double y, double z, float range) {
        BlockPos to = ground(who.world, new BlockPos(x, y, z));
        Ways w = new Ways();
        w.setCanEnterDoors(true);
        w.init(new Land(who.world, new BlockPos(who), (int) (range + 8)), who);
        try {
            return w.search(new PathPoint(to.getX(), to.getY(), to.getZ()), range);
        } finally {
            w.postProcess();
        }
    }

    /** A place in the air means the ground under it; one inside the ground, the top of it. */
    private static BlockPos ground(World world, BlockPos to) {
        if (world.isAirBlock(to)) {
            BlockPos p = to.down();
            while (p.getY() > 0 && world.isAirBlock(p)) p = p.down();
            return p.getY() > 0 ? p.up() : to;
        }
        while (to.getY() < 256 && world.getBlockState(to).getMaterial().isSolid()) to = to.up();
        return to;
    }

    private double[] search(PathPoint goal, float range) {
        PathPoint start = getStart(), best = start;
        float nearest = start.distanceTo(goal);
        PathPoint[] next = new PathPoint[8];
        PathHeap open = new PathHeap();
        start.distanceToTarget = nearest;
        open.addPoint(start);
        for (int i = 1; i < PLACES && !open.isPathEmpty(); i++) {
            PathPoint p = open.dequeue();
            p.visited = true;
            if (p.distanceManhattan(goal) <= 1) break;
            if (p.distanceTo(start) >= range) continue;
            int n = findPathOptions(next, p, goal, range);
            for (int k = 0; k < n; k++) {
                PathPoint q = next[k];
                float step = p.distanceTo(q), total = p.totalPathDistance + step + q.costMalus, left = q.distanceTo(goal);
                q.distanceFromOrigin = p.distanceFromOrigin + step;
                if (q.distanceFromOrigin >= range || q.isAssigned() && total >= q.totalPathDistance) continue;
                q.previous = p;
                q.totalPathDistance = total;
                if (left < nearest) {
                    nearest = left;
                    best = q;
                }
                if (q.isAssigned()) {
                    open.changeDistance(q, total + left * 1.5f);
                } else {
                    q.distanceToTarget = total + left * 1.5f;
                    open.addPoint(q);
                }
            }
        }
        int size = 1;
        for (PathPoint p = best; p.previous != null; p = p.previous) size++;
        double[] way = new double[size * 3];
        for (PathPoint p = best; p != null; p = p.previous) {
            size--;
            way[size * 3] = p.x + entitySizeX / 2.0;
            way[size * 3 + 1] = p.y;
            way[size * 3 + 2] = p.z + entitySizeZ / 2.0;
        }
        return way;
    }

    @Override
    public int findPathOptions(PathPoint[] out, PathPoint at, PathPoint goal, float range) {
        int n = 0, up = price(body(at.x, at.y + 1, at.z)) < 0 ? 0 : MathHelper.floor(Math.max(1, entity.stepHeight));
        double floor = floor(at.x, at.y, at.z);
        PathPoint[] sides = new PathPoint[4];
        for (int i = 0; i < 4; i++) {
            EnumFacing a = EnumFacing.byHorizontalIndex(i);
            sides[i] = step(at.x + a.getXOffset(), at.y, at.z + a.getZOffset(), up, floor, a);
            if (good(sides[i])) out[n++] = sides[i];
        }
        for (int i = 0; i < 4; i++) {
            if (!passes(sides[i], at) || !passes(sides[i + 1 & 3], at)) continue;
            EnumFacing a = EnumFacing.byHorizontalIndex(i), b = EnumFacing.byHorizontalIndex(i + 1);
            PathPoint corner = step(at.x + a.getXOffset() + b.getXOffset(), at.y, at.z + a.getZOffset() + b.getZOffset(), up, floor, a.getZOffset() != 0 ? a : b);
            if (good(corner)) out[n++] = corner;
        }
        return n;
    }

    private static boolean good(PathPoint p) {
        return p != null && !p.visited && p.costMalus >= 0;
    }

    /** It can cut the corner by this side: neither a wall nor a step up. An abyss is no trouble. */
    private static boolean passes(PathPoint side, PathPoint at) {
        return side != null && side.y <= at.y && (side.y < at.y || side.costMalus >= 0);
    }

    /** Where it would end if it went into this cell, or null if it does not fit. What it must not step on has a price under 0. */
    private PathPoint step(int x, int y, int z, int up, double from, EnumFacing way) {
        if (floor(x, y, z) - from > Math.max(1.125, entity.stepHeight)) return null;
        PathNodeType t = body(x, y, z);
        PathPoint p = price(t) < 0 ? null : place(x, y, z, t);
        if (t == PathNodeType.WALKABLE) return p;
        if (p == null && up > 0 && t != PathNodeType.FENCE && t != PathNodeType.TRAPDOOR) {
            p = step(x, y + 1, z, up - 1, from, way);
            if (p != null && (p.nodeType == PathNodeType.OPEN || p.nodeType == PathNodeType.WALKABLE) && entity.width < 1) {
                // Before it climbs, there has to be room over its head.
                int bx = x - way.getXOffset(), bz = z - way.getZOffset();
                double half = entity.width / 2;
                AxisAlignedBB over = new AxisAlignedBB(bx + 0.5 - half, floor(bx, y + 1, bz) + 0.001, bz + 0.5 - half,
                        bx + 0.5 + half, floor(p.x, p.y, p.z) + entity.height - 0.002, bz + 0.5 + half);
                if (entity.world.collidesWithAnyBlock(over)) p = null;
            }
        }
        if (t == PathNodeType.WATER && body(x, y - 1, z) == PathNodeType.WATER) {
            // It goes along the bottom, as if it did not know how to swim: how deep it goes is up to its mind.
            while (y > 0) {
                t = body(x, --y, z);
                if (t != PathNodeType.WATER) return p;
                p = place(x, y, z, t);
            }
        }
        for (int fall = 0; t == PathNodeType.OPEN; fall++) {
            if (--y < 0 || fall >= entity.getMaxFallHeight()) return abyss(x, y, z);
            t = body(x, y, z);
            if (price(t) < 0) return abyss(x, y, z);
            if (t != PathNodeType.OPEN) p = place(x, y, z, t);
        }
        return p;
    }

    private static PathPoint abyss(int x, int y, int z) {
        PathPoint p = new PathPoint(x, y, z);
        p.costMalus = -1;
        return p;
    }

    private PathPoint place(int x, int y, int z, PathNodeType t) {
        PathPoint p = openPoint(x, y, z);
        p.nodeType = t;
        p.costMalus = Math.max(p.costMalus, price(t));
        return p;
    }

    private float price(PathNodeType t) {
        return entity.getPathPriority(t);
    }

    /** Height of what is under a cell. */
    private double floor(int x, int y, int z) {
        BlockPos under = new BlockPos(x, y - 1, z);
        return y - 1 + blockaccess.getBlockState(under).getBoundingBox(blockaccess, under).maxY;
    }

    private static long key(int x, int y, int z) {
        return (x & 0x3FFFFFFL) << 38 | (z & 0x3FFFFFFL) << 12 | y & 0xFFF;
    }

    /** What its whole body would find there. */
    private PathNodeType body(int x, int y, int z) {
        return getPathNodeType(blockaccess, x, y, z, entity, entitySizeX, entitySizeY, entitySizeZ, getCanOpenDoors(), getCanEnterDoors());
    }

    @Override
    public PathNodeType getPathNodeType(IBlockAccess world, int x, int y, int z, EntityLiving who, int wide, int high, int deep, boolean opens, boolean enters) {
        long key = key(x, y, z);
        PathNodeType known = bodies.get(key);
        if (known != null) return known;
        EnumSet<PathNodeType> all = EnumSet.noneOf(PathNodeType.class);
        /*? if >=1.12.2 {*/currentEntity = who;/*?}*/
        PathNodeType corner = /*? if >=1.12 {*/getPathNodeType/*?} else {*//*whole*//*?}*/(world, x, y, z, wide, high, deep, opens, enters, all, PathNodeType.BLOCKED, new BlockPos(who)), worst = PathNodeType.BLOCKED;
        /*? if >=1.12.2 {*/currentEntity = null;/*?}*/
        if (all.contains(PathNodeType.FENCE)) {
            worst = PathNodeType.FENCE;
        } else {
            for (PathNodeType t : all) {
                if (who.getPathPriority(t) >= who.getPathPriority(worst)) worst = t;
                if (who.getPathPriority(t) < 0) {
                    worst = t;
                    break;
                }
            }
            // One foot on the ground is enough for the wide ones.
            if (corner == PathNodeType.OPEN && wide <= 1 && who.getPathPriority(worst) == 0) worst = PathNodeType.OPEN;
        }
        bodies.put(key, worst);
        return worst;
    }

    //? if >=1.9.4 <1.12 {
    /*private PathNodeType cell(IBlockAccess world, int x, int y, int z) {
        return getPathNodeType(world, x, y, z);
    }
    *///?}

    //? if <1.12 {
    /*// What 1.12 does in a method of its own.
    private PathNodeType whole(IBlockAccess world, int x, int y, int z, int wide, int high, int deep, boolean opens, boolean enters, EnumSet<PathNodeType> all, PathNodeType corner, BlockPos feet) {
        for (int i = 0; i < wide; i++) for (int j = 0; j < high; j++) for (int k = 0; k < deep; k++) {
            PathNodeType t = cell(world, x + i, y + j, z + k);
            if (t == PathNodeType.DOOR_WOOD_CLOSED && opens && enters) t = PathNodeType.WALKABLE;
            if (t == PathNodeType.DOOR_OPEN && !enters) t = PathNodeType.BLOCKED;
            if (t == PathNodeType.RAIL && !isRail(world, feet) && !isRail(world, feet.down())) t = PathNodeType.FENCE;
            if (i + j + k == 0) corner = t;
            all.add(t);
        }
        return corner;
    }

    private static boolean isRail(IBlockAccess world, BlockPos at) {
        return world.getBlockState(at).getBlock() instanceof net.minecraft.block.BlockRailBase;
    }
    *///?}

    /*? if >=1.9.4 {*/@Override/*?}*/
    /*? if >=1.9.4 {*/public PathNodeType getPathNodeType/*?} else {*//*private PathNodeType cell*//*?}*/(IBlockAccess world, int x, int y, int z) {
        long key = key(x, y, z);
        PathNodeType t = cells.get(key);
        if (t == null) cells.put(key, t = /*? if >=1.9.4 {*/super/*?} else {*//*WalkNodeProcessor*//*?}*/.getPathNodeType(world, x, y, z));
        return t;
    }
}
