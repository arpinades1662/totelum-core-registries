package totelumarpinades.registries.mixin;

import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import totelumarpinades.registries.impl.client.HeldHooks;

/** An item in the hand can use the wheel and slow the view down while it zooms. */
@Mixin(MouseHandler.class)
abstract class MouseMixin {
    @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
    private void totelumregistries$wheel(long window, double sideways, double amount, CallbackInfo c) {
        if (HeldHooks.scroll(amount)) c.cancel();
    }

    @ModifyArg(method = "turnPlayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"), index = 0)
    private double totelumregistries$yaw(double yaw) {
        return yaw * HeldHooks.sensitivity();
    }

    @ModifyArg(method = "turnPlayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"), index = 1)
    private double totelumregistries$pitch(double pitch) {
        return pitch * HeldHooks.sensitivity();
    }
}