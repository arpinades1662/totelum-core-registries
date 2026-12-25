//? if >=1.21.4 {
/*package totelumarpinades.registries.mixin;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import totelumarpinades.registries.api.Totelum;
import totelumarpinades.registries.impl.Ids;
import totelumarpinades.registries.impl.client.MeshModel;

//? if >=26.4 {
/^import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
^///?} else {
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
//?}

@Mixin(SpecialModelRenderers.class)
abstract class SpecialModelsMixin {
    //? if >=26.4 {
    /^@Inject(method = "bootstrap", at = @At("TAIL"))
    private static void totelumregistries$mesh(WritableRegistry<MapCodec<? extends SpecialModelRenderer.Unbaked<?>>> registry, CallbackInfo c) {
        Registry.register(registry, Ids.of(Totelum.ID + ":mesh"), MeshModel.Unbaked.CODEC);
    }
    ^///?} elif >=26.1 {
    /^@Shadow @Final private static ExtraCodecs.LateBoundIdMapper<ResourceLocation, MapCodec<? extends SpecialModelRenderer.Unbaked<?>>> ID_MAPPER;

    @Inject(method = "bootstrap", at = @At("TAIL"))
    private static void totelumregistries$mesh(CallbackInfo c) {
        ID_MAPPER.put(Ids.of(Totelum.ID + ":mesh"), MeshModel.Unbaked.CODEC);
    }
    ^///?} else {
    @Shadow @Final private static ExtraCodecs.LateBoundIdMapper<ResourceLocation, MapCodec<? extends SpecialModelRenderer.Unbaked>> ID_MAPPER;

    @Inject(method = "bootstrap", at = @At("TAIL"))
    private static void totelumregistries$mesh(CallbackInfo c) {
        ID_MAPPER.put(Ids.of(Totelum.ID + ":mesh"), MeshModel.Unbaked.CODEC);
    }
    //?}
}
*///?}