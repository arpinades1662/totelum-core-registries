//? if <1.8 {
package totelumarpinades.registries.old;

import net.minecraft.util.EnumFacing;

public final class OnEnumFacing {
    /** South, west, north and east, by where they point to: the names of these two were the other way round. */
    private static final int[] AROUND = {3, 4, 2, 5};

    private OnEnumFacing() {
    }

    public static EnumFacing byHorizontalIndex(int i) {
        return EnumFacing.byIndex(AROUND[i & 3]);
    }

    public static EnumFacing getOpposite(EnumFacing f) {
        return EnumFacing.byIndex(f.ordinal() ^ 1);
    }
}
//?}
