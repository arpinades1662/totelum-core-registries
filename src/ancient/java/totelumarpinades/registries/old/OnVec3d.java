//? if <1.10 {
package totelumarpinades.registries.old;

import net.minecraft.util.math.Vec3d;

public final class OnVec3d {
    private OnVec3d() {
    }

    public static double lengthSquared(Vec3d v) {
        return v.x * v.x + v.y * v.y + v.z * v.z;
    }

    //? if >=1.8 <1.9 {
    private static final Vec3d NONE = new Vec3d(0, 0, 0);

    public static Vec3d ZERO() {
        return NONE;
    }

    public static Vec3d scale(Vec3d v, double by) {
        return new Vec3d(v.x * by, v.y * by, v.z * by);
    }
    //?}
    //? if <1.8 {
    public static Vec3d make(double x, double y, double z) {
        return Vec3d.createVectorHelper(x, y, z);
    }

    /** One for each: the game changes those that it is given. */
    public static Vec3d ZERO() {
        return make(0, 0, 0);
    }

    public static Vec3d scale(Vec3d v, double by) {
        return make(v.x * by, v.y * by, v.z * by);
    }

    public static Vec3d add(Vec3d v, Vec3d other) {
        return make(v.x + other.x, v.y + other.y, v.z + other.z);
    }
    //?}
}
//?}
