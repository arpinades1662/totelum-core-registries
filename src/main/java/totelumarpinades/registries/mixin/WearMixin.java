package totelumarpinades.registries.mixin;

//? if >=1.15 {
import com.mojang.blaze3d.vertex.PoseStack;
//?}
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import totelumarpinades.registries.impl.client.Wearing;

//? if >=1.15 {
import totelumarpinades.registries.impl.client.Sheets;
//?}
//? if >=1.21.9 {
/*import net.minecraft.client.renderer.SubmitNodeCollector;
*///?} elif >=1.15 {
import net.minecraft.client.renderer.MultiBufferSource;
//?}
//? if >=1.21.2 {
/*import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
*///?} else {
import net.minecraft.world.entity.LivingEntity;
//?}
//? if <1.20.5 {
import net.minecraft.world.entity.EquipmentSlot;
//?}

/** The clothes that draw themselves go on after the armor. */
@Mixin(HumanoidArmorLayer.class)
abstract class WearMixin {
    //? if >=1.21.9 {
    /*@Inject(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/HumanoidRenderState;FF)V", at = @At("TAIL"))
    private void totelumregistries$wear(PoseStack pose, SubmitNodeCollector nodes, int light, HumanoidRenderState who, float yaw, float pitch, CallbackInfo c) {
        EntityModel<?> body = ((RenderLayer<?, ?>) (Object) this).getParentModel();
        if (body instanceof HumanoidModel) Wearing.draw(who, (HumanoidModel<?>) body, pose, new Sheets(nodes), light);
    }
    *///?} elif >=1.21.2 {
    /*@Inject(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/client/renderer/entity/state/HumanoidRenderState;FF)V", at = @At("TAIL"))
    private void totelumregistries$wear(PoseStack pose, MultiBufferSource buffers, int light, HumanoidRenderState who, float yaw, float pitch, CallbackInfo c) {
        EntityModel<?> body = ((RenderLayer<?, ?>) (Object) this).getParentModel();
        if (body instanceof HumanoidModel) Wearing.draw(who, (HumanoidModel<?>) body, pose, new Sheets(buffers), light);
    }
    *///?} elif <1.15 {
    /*@Inject(method = "render(Lnet/minecraft/world/entity/LivingEntity;FFFFFFF)V", at = @At("TAIL"))
    private void totelumregistries$wear(LivingEntity who, float swing, float amount, float partial, float age, float yaw, float pitch, float scale, CallbackInfo c) {
        EntityModel<?> body = ((RenderLayer<?, ?>) (Object) this).getParentModel();
        if (body instanceof HumanoidModel) Wearing.draw(who, (HumanoidModel<?>) body);
    }
    *///?} else {
    @Inject(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/LivingEntity;FFFFFF)V", at = @At("TAIL"))
    private void totelumregistries$wear(PoseStack pose, MultiBufferSource buffers, int light, LivingEntity who, float swing, float amount, float partial, float age, float yaw, float pitch, CallbackInfo c) {
        EntityModel<?> body = ((RenderLayer<?, ?>) (Object) this).getParentModel();
        if (body instanceof HumanoidModel) Wearing.draw(who, (HumanoidModel<?>) body, pose, new Sheets(buffers), light);
    }
    //?}

    // Here the armor always has a texture, by its name: ours have none.
    //? if <1.20.5 {
    @Inject(method = "renderArmorPiece", at = @At("HEAD"), cancellable = true)
    //? if >=1.16 {
    private void totelumregistries$plain(PoseStack pose, MultiBufferSource buffers, LivingEntity who, EquipmentSlot slot, int light, HumanoidModel<?> model, CallbackInfo c) {
    //?} elif <1.15 {
    /*private void totelumregistries$plain(LivingEntity who, float swing, float amount, float partial, float age, float yaw, float pitch, float scale, EquipmentSlot slot, CallbackInfo c) {
    *///?} else {
    /*private void totelumregistries$plain(PoseStack pose, MultiBufferSource buffers, LivingEntity who, float swing, float amount, float partial, float age, float yaw, float pitch, EquipmentSlot slot, int light, CallbackInfo c) {
    *///?}
        if (Wearing.has(who.getItemBySlot(slot))) c.cancel();
    }
    //?}
}
