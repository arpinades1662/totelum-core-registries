//? if >=1.21.4 {
/*package totelumarpinades.registries.mixin;

import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import totelumarpinades.registries.impl.client.MeshModel;

//? if >=1.21.9 {
import net.minecraft.world.entity.ItemOwner;
//?} else {
/^import net.minecraft.world.entity.LivingEntity;
^///?}

// A special model only gets the stack: this remembers where it is about to be drawn.
@Mixin(ItemModelResolver.class)
abstract class ItemViewMixin {
    //? if >=1.21.9 {
    @Inject(method = "appendItemLayers", at = @At("HEAD"))
    private void totelumregistries$view(ItemStackRenderState state, ItemStack stack, ItemDisplayContext context, Level level, ItemOwner owner, int seed, CallbackInfo c) {
        MeshModel.next(context);
    }
    //?} else {
    /^@Inject(method = "appendItemLayers", at = @At("HEAD"))
    private void totelumregistries$view(ItemStackRenderState state, ItemStack stack, ItemDisplayContext context, Level level, LivingEntity owner, int seed, CallbackInfo c) {
        MeshModel.next(context);
    }
    ^///?}
}
*///?}