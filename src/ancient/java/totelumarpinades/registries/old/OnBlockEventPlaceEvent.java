//? if <1.8 {
package totelumarpinades.registries.old;

import net.minecraft.block.state.IBlockState;
import net.minecraftforge.event.world.BlockEvent;

public final class OnBlockEventPlaceEvent {
    private OnBlockEventPlaceEvent() {
    }

    public static IBlockState getPlacedBlock(BlockEvent.PlaceEvent e) {
        return States.of(e.placedBlock, e.blockMetadata);
    }
}
//?}
