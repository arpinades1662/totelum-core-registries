package totelumarpinades.registries.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import totelumarpinades.registries.impl.client.HeldHooks;

//? if >=26.2 {
/*import net.minecraft.client.gui.Hud;
*///?} else {
import net.minecraft.client.gui.Gui;
//?}

//? if >=26.2 {
/*@Mixin(Hud.class)
*///?} else {
@Mixin(Gui.class)
//?}
abstract class CrosshairMixin {
    //? if >=26.1 {
    /*@Inject(method = "extractCrosshair", at = @At("HEAD"), cancellable = true)
    *///?} else {
    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    //?}
    private void totelumregistries$crosshair(CallbackInfo c) {
        if (HeldHooks.hidesCrosshair()) c.cancel();
    }
}