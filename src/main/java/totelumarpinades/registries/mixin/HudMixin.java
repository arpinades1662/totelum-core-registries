//? if fabric && <1.15.1 {
/*package totelumarpinades.registries.mixin;

import net.minecraft.client.gui.Gui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import totelumarpinades.registries.impl.client.ClientHooks;

// Over the rest of the interface: there is no event for it.
@Mixin(Gui.class)
abstract class HudMixin {
    @Inject(method = "render", at = @At("TAIL"))
    private void totelumregistries$hud(float partial, CallbackInfo c) {
        ClientHooks.hud();
    }
}
*///?}
//? if forge && ((>=1.21 && <1.21.1) || (>=1.21.6 && <1.21.8)) {
/*package totelumarpinades.registries.mixin;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import totelumarpinades.registries.impl.client.CanvasImpl;
import totelumarpinades.registries.impl.client.ClientHooks;

// The first Forge of these versions came without the event of the layers.
@Mixin(Gui.class)
abstract class HudMixin {
    @Inject(method = "render", at = @At("TAIL"))
    private void totelumregistries$hud(GuiGraphics g, DeltaTracker delta, CallbackInfo c) {
        ClientHooks.hud(new CanvasImpl(g));
    }
}
*///?}
