//? if <1.8 {
package totelumarpinades.registries.old;

import net.minecraft.block.state.IBlockState;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;

public final class OnExtendedBlockStorage {
    private OnExtendedBlockStorage() {
    }

    public static IBlockState get(ExtendedBlockStorage from, int x, int y, int z) {
        return States.of(from.getBlockByExtId(x, y, z), from.getExtBlockMetadata(x, y, z));
    }
}
//?}
