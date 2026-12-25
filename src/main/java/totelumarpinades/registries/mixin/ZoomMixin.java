package totelumarpinades.registries.mixin;

import net.minecraft.client.player.AbstractClientPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import totelumarpinades.registries.impl.client.HeldHooks;

@Mixin(AbstractClientPlayer.class)
abstract class ZoomMixin {
    @Inject(method = "getFieldOfViewModifier", at = @At("RETURN"), cancellable = true)
    private void totelumregistries$zoom(CallbackInfoReturnable<Float> c) {
        float zoom = HeldHooks.zoom(c.getReturnValueF());
        if (zoom != c.getReturnValueF()) c.setReturnValue(zoom);
    }
}