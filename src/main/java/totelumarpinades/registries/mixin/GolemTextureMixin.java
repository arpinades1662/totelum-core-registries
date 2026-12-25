package totelumarpinades.registries.mixin;

import net.minecraft.client.renderer.entity.IronGolemRenderer;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import totelumarpinades.registries.impl.client.Textures;

//? if >=1.21.11 {
/*import net.minecraft.world.entity.animal.golem.IronGolem;
*///?} else {
import net.minecraft.world.entity.animal.IronGolem;
//?}
//? if >=1.21.2 {
/*import net.minecraft.client.renderer.entity.state.IronGolemRenderState;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;
import java.util.WeakHashMap;
*///?}

@Mixin(IronGolemRenderer.class)
abstract class GolemTextureMixin {
    //? if >=1.21.2 {
    /*//? if >=1.21.11 {
    /^private static final String GOLEM = "net/minecraft/world/entity/animal/golem/IronGolem";
    ^///?} else {
    private static final String GOLEM = "net/minecraft/world/entity/animal/IronGolem";
    //?}

    /^* The renderer no longer sees the entity, only its state. ^/
    @Unique
    private final Map<IronGolemRenderState, ResourceLocation> totelumregistries$textures = new WeakHashMap<>();

    @Inject(method = "extractRenderState(L" + GOLEM + ";Lnet/minecraft/client/renderer/entity/state/IronGolemRenderState;F)V", at = @At("TAIL"))
    private void totelumregistries$remember(IronGolem golem, IronGolemRenderState state, float partialTick, CallbackInfo c) {
        ResourceLocation id = Textures.ofGolem(golem);
        if (id == null) totelumregistries$textures.remove(state);
        else totelumregistries$textures.put(state, id);
    }

    @Inject(method = "getTextureLocation(Lnet/minecraft/client/renderer/entity/state/IronGolemRenderState;)Lnet/minecraft/resources/ResourceLocation;", at = @At("HEAD"), cancellable = true)
    private void totelumregistries$texture(IronGolemRenderState state, CallbackInfoReturnable<ResourceLocation> c) {
        ResourceLocation id = totelumregistries$textures.get(state);
        if (id != null) c.setReturnValue(id);
    }
    *///?} else {
    @Inject(method = "getTextureLocation(Lnet/minecraft/world/entity/animal/IronGolem;)Lnet/minecraft/resources/ResourceLocation;", at = @At("HEAD"), cancellable = true)
    private void totelumregistries$texture(IronGolem golem, CallbackInfoReturnable<ResourceLocation> c) {
        ResourceLocation id = Textures.ofGolem(golem);
        if (id != null) c.setReturnValue(id);
    }
    //?}
}