//? if <1.11.2 {
package totelumarpinades.registries.old;

import net.minecraft.util.EnumActionResult;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

public final class OnPlayerInteractEvent {
    private OnPlayerInteractEvent() {
    }

    // Cancelling is all there is.
    public static void setCancellationResult(PlayerInteractEvent event, EnumActionResult result) {
    }
}
//?}
