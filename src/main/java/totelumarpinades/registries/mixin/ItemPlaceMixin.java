//? if >=1.15 && <1.16 {
/*package totelumarpinades.registries.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import totelumarpinades.registries.impl.client.Meshes;

// The items that draw themselves are not told where they are: see ItemMeshMixin.
@Mixin(ItemRenderer.class)
abstract class ItemPlaceMixin {
    @Inject(method = "render", at = @At("HEAD"))
    private void totelumregistries$place(ItemStack stack, ItemTransforms.TransformType view, boolean left, PoseStack pose, MultiBufferSource buffers, int light, int overlay, BakedModel model, CallbackInfo c) {
        Meshes.place = view.name();
    }
}
*///?} elif <1.15 {
/*package totelumarpinades.registries.mixin;

import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import totelumarpinades.registries.impl.client.Meshes;

// The items that draw themselves are not told where they are: see ItemMeshMixin. Only those on the ground do not go through here.
@Mixin(ItemRenderer.class)
abstract class ItemPlaceMixin {
    private static final String PLACED = "renderStatic(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/client/resources/model/BakedModel;Lnet/minecraft/client/renderer/block/model/ItemTransforms$TransformType;Z)V";
    private static final String GUI = "renderGuiItem(Lnet/minecraft/world/item/ItemStack;IILnet/minecraft/client/resources/model/BakedModel;)V";

    @Inject(method = PLACED, at = @At("HEAD"))
    private void totelumregistries$place(ItemStack stack, BakedModel model, ItemTransforms.TransformType view, boolean left, CallbackInfo c) {
        Meshes.place = view.name();
    }

    @Inject(method = GUI, at = @At("HEAD"))
    private void totelumregistries$gui(ItemStack stack, int x, int y, BakedModel model, CallbackInfo c) {
        Meshes.place = "GUI";
    }

    @Inject(method = {PLACED, GUI}, at = @At("RETURN"))
    private void totelumregistries$ground(CallbackInfo c) {
        Meshes.place = "GROUND";
    }
}
*///?}
