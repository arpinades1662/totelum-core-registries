package totelumarpinades.registries.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import totelumarpinades.registries.impl.EntityHooks;

/** Players die in their own way, without going through the one of the rest. */
@Mixin(ServerPlayer.class)
abstract class ServerPlayerMixin {
    @Inject(method = "die", at = @At("HEAD"))
    private void totelumregistries$die(DamageSource source, CallbackInfo c) {
        EntityHooks.die((ServerPlayer) (Object) this, source);
    }
}
