package totelumarpinades.registries.mixin;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.InteractionHand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import totelumarpinades.registries.impl.client.HeldHooks;

//? if >=1.21.9 {
/*import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import totelumarpinades.registries.impl.client.PosedArms;
*///?} elif >=1.21.4 {
/*import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.entity.state.PlayerRenderState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import totelumarpinades.registries.impl.client.PosedArms;
*///?} elif >=1.21.2 {
/*import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.entity.state.PlayerRenderState;
import net.minecraft.world.item.ItemUseAnimation;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import totelumarpinades.registries.impl.client.PosedArms;
*///?} else {
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
//?}

/** Both hands on the item, pointing ahead, as with a drawn bow: with a crossbow the arm turns inwards. */
//? if >=1.21.9 {
/*@Mixin(AvatarRenderer.class)
abstract class ArmPoseMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V", at = @At("TAIL"))
    private void totelumregistries$arms(Avatar who, AvatarRenderState state, float partial, CallbackInfo c) {
        ((PosedArms) state).totelumregistries$arms(HeldHooks.arms(who));
    }

    @Inject(method = "getArmPose(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/client/model/HumanoidModel$ArmPose;", at = @At("HEAD"), cancellable = true)
    private static void totelumregistries$pose(Avatar who, ItemStack stack, InteractionHand hand, CallbackInfoReturnable<HumanoidModel.ArmPose> c) {
        if (hand == InteractionHand.MAIN_HAND && HeldHooks.twoHanded(stack)) c.setReturnValue(HumanoidModel.ArmPose.BOW_AND_ARROW);
    }
}
*///?} elif >=1.21.4 {
/*@Mixin(PlayerRenderer.class)
abstract class ArmPoseMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/client/player/AbstractClientPlayer;Lnet/minecraft/client/renderer/entity/state/PlayerRenderState;F)V", at = @At("TAIL"))
    private void totelumregistries$arms(AbstractClientPlayer who, PlayerRenderState state, float partial, CallbackInfo c) {
        ((PosedArms) state).totelumregistries$arms(HeldHooks.arms(who));
    }

    //? if neoforge && <1.21.5 {
    /^// NeoForge asks in another way, and nobody calls the one of the game.
    @Inject(method = "getArmPose(Lnet/minecraft/client/player/AbstractClientPlayer;Lnet/minecraft/world/entity/HumanoidArm;)Lnet/minecraft/client/model/HumanoidModel$ArmPose;", at = @At("HEAD"), cancellable = true)
    private static void totelumregistries$pose(AbstractClientPlayer who, net.minecraft.world.entity.HumanoidArm arm, CallbackInfoReturnable<HumanoidModel.ArmPose> c) {
        if (!HeldHooks.twoHanded(who.getMainHandItem())) return;
        c.setReturnValue(who.getMainArm() == arm ? HumanoidModel.ArmPose.BOW_AND_ARROW : who.getOffhandItem().isEmpty() ? HumanoidModel.ArmPose.EMPTY : HumanoidModel.ArmPose.ITEM);
    }
    ^///?} else {
    @Inject(method = "getArmPose(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/client/model/HumanoidModel$ArmPose;", at = @At("HEAD"), cancellable = true)
    private static void totelumregistries$pose(Player who, ItemStack stack, InteractionHand hand, CallbackInfoReturnable<HumanoidModel.ArmPose> c) {
        if (hand == InteractionHand.MAIN_HAND && HeldHooks.twoHanded(stack)) c.setReturnValue(HumanoidModel.ArmPose.BOW_AND_ARROW);
    }
    //?}
}
*///?} elif >=1.21.2 {
/*@Mixin(PlayerRenderer.class)
abstract class ArmPoseMixin {
    // Here the pose comes from the state, which does not know the item.
    @Inject(method = "extractRenderState(Lnet/minecraft/client/player/AbstractClientPlayer;Lnet/minecraft/client/renderer/entity/state/PlayerRenderState;F)V", at = @At("TAIL"))
    private void totelumregistries$pose(AbstractClientPlayer who, PlayerRenderState state, float partial, CallbackInfo c) {
        ((PosedArms) state).totelumregistries$arms(HeldHooks.arms(who));
        if (!HeldHooks.twoHanded(who.getMainHandItem())) return;
        state.useItemHand = InteractionHand.MAIN_HAND;
        state.useItemRemainingTicks = 1;
        state.mainHandState.useAnimation = ItemUseAnimation.BOW;
    }
}
*///?} else {
@Mixin(PlayerRenderer.class)
abstract class ArmPoseMixin {
    @Inject(method = "getArmPose", at = @At("HEAD"), cancellable = true)
    //? if >=1.16 {
    private static void totelumregistries$pose(AbstractClientPlayer who, InteractionHand hand, CallbackInfoReturnable<HumanoidModel.ArmPose> c) {
    //?} else {
    /*private void totelumregistries$pose(AbstractClientPlayer who, net.minecraft.world.item.ItemStack main, net.minecraft.world.item.ItemStack off, InteractionHand hand, CallbackInfoReturnable<HumanoidModel.ArmPose> c) {
    *///?}
        if (hand == InteractionHand.MAIN_HAND && HeldHooks.twoHanded(who.getMainHandItem())) c.setReturnValue(HumanoidModel.ArmPose.BOW_AND_ARROW);
    }
}
//?}