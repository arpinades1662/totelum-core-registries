//? if <1.9 {
package totelumarpinades.registries.old;

import net.minecraft.util.math.AxisAlignedBB;

public final class OnAxisAlignedBB {
    private OnAxisAlignedBB() {
    }

    public static AxisAlignedBB shrink(AxisAlignedBB box, double by) {
        return box.contract(by, by, by);
    }

    //? if <1.8 {
    public static AxisAlignedBB make(double x, double y, double z, double toX, double toY, double toZ) {
        return AxisAlignedBB.getBoundingBox(Math.min(x, toX), Math.min(y, toY), Math.min(z, toZ), Math.max(x, toX), Math.max(y, toY), Math.max(z, toZ));
    }

    /** The one of this version moves the box itself. */
    public static AxisAlignedBB offset(AxisAlignedBB box, double x, double y, double z) {
        return box.copy().offset(x, y, z);
    }
    //?}
}
//?}
