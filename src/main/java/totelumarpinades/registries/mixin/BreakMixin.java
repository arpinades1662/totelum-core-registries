//? if fabric && (<1.14.4 || (>=1.15 && <1.15.2) || (>=1.16 && <1.16.2)) {
/*package totelumarpinades.registries.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import totelumarpinades.registries.impl.Hooks;

// Where the later Fabric API asks it, once the game itself has allowed it.
@Mixin(ServerPlayerGameMode.class)
abstract class BreakMixin {
    @Shadow
    public ServerLevel level;
    @Shadow
    public ServerPlayer player;

    //? if <1.14.4 {
    /^// The step that removes it has no name of its own here. The player is told that the block is still there: the game does not.
    @Inject(method = "destroyBlock", at = @At(value = "INVOKE", target = "method_14265", remap = false), cancellable = true)
    private void totelumregistries$break(BlockPos pos, CallbackInfoReturnable<Boolean> info) {
        if (Hooks.canBreak(level, player, pos, level.getBlockState(pos))) return;
        player.connection.send(new net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket(level, pos));
        info.setReturnValue(false);
    }
    ^///?} else {
    @Inject(method = "destroyBlock", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;playerWillDestroy(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/entity/player/Player;)V"), cancellable = true)
    private void totelumregistries$break(BlockPos pos, CallbackInfoReturnable<Boolean> info) {
        if (!Hooks.canBreak(level, player, pos, level.getBlockState(pos))) info.setReturnValue(false);
    }
    //?}
}
*///?}
