//? if <1.8 {
package net.minecraft.util.math;

/** Those of the later versions. */
public class Vec3i implements Comparable<Vec3i> {
    public static final Vec3i NULL_VECTOR = new Vec3i(0, 0, 0);
    private final int x;
    private final int y;
    private final int z;

    public Vec3i(int x, int y, int z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public Vec3i(double x, double y, double z) {
        this((int) Math.floor(x), (int) Math.floor(y), (int) Math.floor(z));
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getZ() {
        return z;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Vec3i)) return false;
        Vec3i v = (Vec3i) o;
        return getX() == v.getX() && getY() == v.getY() && getZ() == v.getZ();
    }

    @Override
    public int hashCode() {
        return (getY() + getZ() * 31) * 31 + getX();
    }

    @Override
    public int compareTo(Vec3i v) {
        return getY() != v.getY() ? getY() - v.getY() : getZ() != v.getZ() ? getZ() - v.getZ() : getX() - v.getX();
    }

    public Vec3i crossProduct(Vec3i v) {
        return new Vec3i(getY() * v.getZ() - getZ() * v.getY(), getZ() * v.getX() - getX() * v.getZ(), getX() * v.getY() - getY() * v.getX());
    }

    public double getDistance(int x, int y, int z) {
        return Math.sqrt(distanceSq(x, y, z));
    }

    public double distanceSq(double x, double y, double z) {
        double dx = getX() - x, dy = getY() - y, dz = getZ() - z;
        return dx * dx + dy * dy + dz * dz;
    }

    public double distanceSqToCenter(double x, double y, double z) {
        return distanceSq(x - 0.5, y - 0.5, z - 0.5);
    }

    public double distanceSq(Vec3i to) {
        return distanceSq(to.getX(), to.getY(), to.getZ());
    }

    @Override
    public String toString() {
        return "(" + getX() + ", " + getY() + ", " + getZ() + ")";
    }
}
//?}
