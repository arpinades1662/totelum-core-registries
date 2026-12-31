//? if <1.8 {
package net.minecraft.util.math;

import net.minecraft.entity.Entity;
import net.minecraft.util.EnumFacing;

import java.util.Iterator;
import java.util.NoSuchElementException;

/** Those of the later versions, which here are three numbers. */
public class BlockPos extends Vec3i {
    public static final BlockPos ORIGIN = new BlockPos(0, 0, 0);

    public BlockPos(int x, int y, int z) {
        super(x, y, z);
    }

    public BlockPos(double x, double y, double z) {
        super(x, y, z);
    }

    public BlockPos(Entity e) {
        // On a client, the height of the player is that of its eyes.
        this(e.posX, e.boundingBox.minY, e.posZ);
    }

    public BlockPos(Vec3d v) {
        this(v.x, v.y, v.z);
    }

    public BlockPos(Vec3i v) {
        this(v.getX(), v.getY(), v.getZ());
    }

    public BlockPos add(double x, double y, double z) {
        return x == 0 && y == 0 && z == 0 ? this : new BlockPos(getX() + x, getY() + y, getZ() + z);
    }

    public BlockPos add(int x, int y, int z) {
        return x == 0 && y == 0 && z == 0 ? this : new BlockPos(getX() + x, getY() + y, getZ() + z);
    }

    public BlockPos add(Vec3i v) {
        return add(v.getX(), v.getY(), v.getZ());
    }

    public BlockPos subtract(Vec3i v) {
        return add(-v.getX(), -v.getY(), -v.getZ());
    }

    public BlockPos up() {
        return up(1);
    }

    public BlockPos up(int n) {
        return add(0, n, 0);
    }

    public BlockPos down() {
        return up(-1);
    }

    public BlockPos down(int n) {
        return up(-n);
    }

    public BlockPos north() {
        return north(1);
    }

    public BlockPos north(int n) {
        return add(0, 0, -n);
    }

    public BlockPos south() {
        return north(-1);
    }

    public BlockPos south(int n) {
        return north(-n);
    }

    public BlockPos west() {
        return west(1);
    }

    public BlockPos west(int n) {
        return add(-n, 0, 0);
    }

    public BlockPos east() {
        return west(-1);
    }

    public BlockPos east(int n) {
        return west(-n);
    }

    public BlockPos offset(EnumFacing to) {
        return offset(to, 1);
    }

    public BlockPos offset(EnumFacing to, int n) {
        return add(to.getXOffset() * n, to.getYOffset() * n, to.getZOffset() * n);
    }

    @Override
    public BlockPos crossProduct(Vec3i v) {
        return new BlockPos(super.crossProduct(v));
    }

    public long toLong() {
        return (getX() & 0x3FFFFFFL) << 38 | (getY() & 0xFFFL) << 26 | getZ() & 0x3FFFFFFL;
    }

    public static BlockPos fromLong(long all) {
        return new BlockPos((int) (all >> 38), (int) (all << 26 >> 52), (int) (all << 38 >> 38));
    }

    public BlockPos toImmutable() {
        return this;
    }

    public static Iterable<BlockPos> getAllInBox(BlockPos from, BlockPos to) {
        return () -> new Walk(from, to, null);
    }

    public static Iterable<BlockPos> getAllInBox(int x, int y, int z, int toX, int toY, int toZ) {
        return getAllInBox(new BlockPos(x, y, z), new BlockPos(toX, toY, toZ));
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static Iterable<MutableBlockPos> getAllInBoxMutable(BlockPos from, BlockPos to) {
        return () -> (Iterator) new Walk(from, to, new MutableBlockPos());
    }

    public static Iterable<MutableBlockPos> getAllInBoxMutable(int x, int y, int z, int toX, int toY, int toZ) {
        return getAllInBoxMutable(new BlockPos(x, y, z), new BlockPos(toX, toY, toZ));
    }

    private static final class Walk implements Iterator<BlockPos> {
        private final int minX, minY, minZ, wide, high, deep;
        private final MutableBlockPos same;
        private int at;

        Walk(BlockPos a, BlockPos b, MutableBlockPos same) {
            minX = Math.min(a.getX(), b.getX());
            minY = Math.min(a.getY(), b.getY());
            minZ = Math.min(a.getZ(), b.getZ());
            wide = Math.abs(a.getX() - b.getX()) + 1;
            high = Math.abs(a.getY() - b.getY()) + 1;
            deep = Math.abs(a.getZ() - b.getZ()) + 1;
            this.same = same;
        }

        @Override
        public boolean hasNext() {
            return at < wide * high * deep;
        }

        @Override
        public BlockPos next() {
            if (!hasNext()) throw new NoSuchElementException();
            int x = minX + at % wide, y = minY + at / wide % high, z = minZ + at / wide / high;
            at++;
            return same == null ? new BlockPos(x, y, z) : same.setPos(x, y, z);
        }
    }

    public static class MutableBlockPos extends BlockPos {
        private int x;
        private int y;
        private int z;

        public MutableBlockPos() {
            this(0, 0, 0);
        }

        public MutableBlockPos(BlockPos from) {
            this(from.getX(), from.getY(), from.getZ());
        }

        public MutableBlockPos(int x, int y, int z) {
            super(0, 0, 0);
            setPos(x, y, z);
        }

        @Override
        public int getX() {
            return x;
        }

        @Override
        public int getY() {
            return y;
        }

        @Override
        public int getZ() {
            return z;
        }

        public MutableBlockPos setPos(int x, int y, int z) {
            this.x = x;
            this.y = y;
            this.z = z;
            return this;
        }

        public MutableBlockPos setPos(double x, double y, double z) {
            return setPos((int) Math.floor(x), (int) Math.floor(y), (int) Math.floor(z));
        }

        public MutableBlockPos setPos(Entity e) {
            return setPos(e.posX, e.boundingBox.minY, e.posZ);
        }

        public MutableBlockPos setPos(Vec3i v) {
            return setPos(v.getX(), v.getY(), v.getZ());
        }

        public MutableBlockPos move(EnumFacing to) {
            return move(to, 1);
        }

        public MutableBlockPos move(EnumFacing to, int n) {
            return setPos(x + to.getXOffset() * n, y + to.getYOffset() * n, z + to.getZOffset() * n);
        }

        public void setY(int y) {
            this.y = y;
        }

        @Override
        public BlockPos toImmutable() {
            return new BlockPos(x, y, z);
        }
    }
}
//?}
