package totelumarpinades.registries.impl;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import totelumarpinades.registries.api.BlockRef;

final class Refs {
    private Refs() {
    }

    static BlockRef block(Level level, BlockPos pos, BlockState state) {
        return new BlockRef(WorldImpl.dimension(level), pos.getX(), pos.getY(), pos.getZ(), Ids.ofBlock(state.getBlock()));
    }
}