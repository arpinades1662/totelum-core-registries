//? if >=1.21.9 {
/*package totelumarpinades.registries.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.renderer.culling.Frustum;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import totelumarpinades.registries.impl.client.Puffs;

//? if >=26.1 {
/^import net.minecraft.client.renderer.state.level.ParticlesRenderState;
^///?} else {
import net.minecraft.client.renderer.state.ParticlesRenderState;
//?}

// Since 1.21.9 the game only draws the kinds of particles that it knows.
@Mixin(ParticleEngine.class)
abstract class PuffMixin {
    @Inject(method = "extract", at = @At("TAIL"))
    private void totelumregistries$puffs(ParticlesRenderState to, Frustum seen, Camera camera, float partial, CallbackInfo c) {
        Puffs.extract(to, partial);
    }
}
*///?}
