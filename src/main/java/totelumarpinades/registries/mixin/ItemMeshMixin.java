//? if <1.21.4 {
package totelumarpinades.registries.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import totelumarpinades.registries.impl.client.Meshes;

//? if >=1.19.4 {
import net.minecraft.world.item.ItemDisplayContext;
//?} else {
/*import net.minecraft.client.renderer.block.model.ItemTransforms;
*///?}

/** Items whose model has "builtin/entity" as parent end up here. */
@Mixin(BlockEntityWithoutLevelRenderer.class)
abstract class ItemMeshMixin {
    //? if >=1.19.4 {
    @Inject(method = "renderByItem", at = @At("HEAD"), cancellable = true)
    private void totelumregistries$mesh(ItemStack stack, ItemDisplayContext view, PoseStack pose, MultiBufferSource buffers, int light, int overlay, CallbackInfo c) {
        if (Meshes.draw(stack, view.name(), pose, buffers, light, overlay)) c.cancel();
    }
    //?} else {
    /*@Inject(method = "renderByItem", at = @At("HEAD"), cancellable = true)
    private void totelumregistries$mesh(ItemStack stack, ItemTransforms.TransformType view, PoseStack pose, MultiBufferSource buffers, int light, int overlay, CallbackInfo c) {
        if (Meshes.draw(stack, view.name(), pose, buffers, light, overlay)) c.cancel();
    }
    *///?}
}
//?}