package totelumarpinades.registries.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import totelumarpinades.registries.impl.client.HeldHooks;
//? if >=1.18.2 {
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
//?}

@Mixin(Minecraft.class)
abstract class ClicksMixin {
    //? if >=1.18.2 {
    @Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
    private void totelumregistries$attack(CallbackInfoReturnable<Boolean> c) {
        if (HeldHooks.takesClicks()) c.setReturnValue(false);
    }
    //?} else {
    /*@Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
    private void totelumregistries$attack(CallbackInfo c) {
        if (HeldHooks.takesClicks()) c.cancel();
    }
    *///?}

    @Inject(method = "continueAttack", at = @At("HEAD"), cancellable = true)
    private void totelumregistries$breaking(boolean down, CallbackInfo c) {
        if (!HeldHooks.takesClicks()) return;
        HeldHooks.stopBreaking();
        c.cancel();
    }

    @Inject(method = "startUseItem", at = @At("HEAD"), cancellable = true)
    private void totelumregistries$use(CallbackInfo c) {
        if (HeldHooks.takesUse()) c.cancel();
    }
}