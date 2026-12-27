//? if fabric {
package totelumarpinades.registries.mixin;

import net.minecraft.network.Connection;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import totelumarpinades.registries.impl.Hooks;

//? if >=1.20.2 {
/*import net.minecraft.server.network.CommonListenerCookie;
*///?}

/** Where Forge and NeoForge also do it. The events of Fabric come before the player is in the world, and when it leaves, from the thread of the network. */
@Mixin(PlayerList.class)
abstract class PlayerListMixin {
    //? if >=1.20.2 {
    /*@Inject(method = "placeNewPlayer", at = @At("TAIL"))
    private void totelumregistries$join(Connection connection, ServerPlayer player, CommonListenerCookie cookie, CallbackInfo c) {
        Hooks.join(player);
    }
    *///?} else {
    @Inject(method = "placeNewPlayer", at = @At("TAIL"))
    private void totelumregistries$join(Connection connection, ServerPlayer player, CallbackInfo c) {
        Hooks.join(player);
    }
    //?}

    @Inject(method = "remove", at = @At("HEAD"))
    private void totelumregistries$leave(ServerPlayer player, CallbackInfo c) {
        Hooks.leave(player);
    }
}
//?}
