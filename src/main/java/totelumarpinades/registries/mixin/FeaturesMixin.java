//? if >=26.2 {
/*package totelumarpinades.registries.mixin;

import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.feature.FeatureRendererMap;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import totelumarpinades.registries.impl.client.DeviceSkin;

// Since 26.2 the game only draws the kinds of things that it knows.
@Mixin(FeatureRenderDispatcher.class)
abstract class FeaturesMixin {
    @Shadow
    @Final
    private FeatureRendererMap featureRenderers;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void totelumregistries$creatures(CallbackInfo c) {
        DeviceSkin.join(featureRenderers);
    }
}
*///?}
