//? if fabric && <1.15 {
/*package totelumarpinades.registries.mixin;

import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import totelumarpinades.registries.impl.client.Puffs;

// After the water, before the hand: there is no event for it.
@Mixin(GameRenderer.class)
abstract class LateMixin {
    @Inject(method = "render(FJ)V", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/GameRenderer;renderHand:Z"))
    private void totelumregistries$late(float partial, long until, CallbackInfo c) {
        Puffs.draw(partial);
    }
}
*///?}
