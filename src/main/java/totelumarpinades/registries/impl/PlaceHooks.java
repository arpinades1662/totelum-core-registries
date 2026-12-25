package totelumarpinades.registries.impl;

import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;
import totelumarpinades.registries.api.Events;

/** Called from BlockItemMixin. */
public final class PlaceHooks {
    private PlaceHooks() {
    }

    public static void place(BlockPlaceContext c, BlockState state) {
        if (c.getPlayer() == null || c.getLevel().isClientSide()) return;
        Events.BLOCK_PLACE.fire(l -> l.accept(new PlayerImpl(c.getPlayer()), Refs.block(c.getLevel(), c.getClickedPos(), state)));
    }
}
