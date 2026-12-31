//? if <1.8 {
package totelumarpinades.registries.old;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;

public final class OnRayTraceResult {
    private OnRayTraceResult() {
    }

    public static BlockPos getBlockPos(RayTraceResult hit) {
        return new BlockPos(hit.blockX, hit.blockY, hit.blockZ);
    }
}
//?}
