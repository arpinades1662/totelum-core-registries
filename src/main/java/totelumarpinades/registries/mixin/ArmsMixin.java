package totelumarpinades.registries.mixin;

import net.minecraft.client.model.HumanoidModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import totelumarpinades.registries.impl.client.HeldHooks;

//? if >=1.21.2 {
/*import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import totelumarpinades.registries.impl.client.PosedArms;
*///?} else {
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
//?}

/** The arms of the players that hold an item with a pose of its own. The armor uses the same model, so it follows them. */
@Mixin(HumanoidModel.class)
abstract class ArmsMixin {
    //? if >=1.21.2 {
    /*@Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At("TAIL"))
    private void totelumregistries$arms(HumanoidRenderState state, CallbackInfo c) {
        HeldHooks.place((HumanoidModel<?>) (Object) this, ((PosedArms) state).totelumregistries$arms());
    }
    *///?} elif <1.15 {
    /*@Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFFF)V", at = @At("TAIL"))
    private void totelumregistries$arms(LivingEntity who, float swing, float amount, float age, float yaw, float pitch, float scale, CallbackInfo c) {
        if (who instanceof Player) HeldHooks.place((HumanoidModel<?>) (Object) this, HeldHooks.arms(who));
    }
    *///?} else {
    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void totelumregistries$arms(LivingEntity who, float swing, float amount, float age, float yaw, float pitch, CallbackInfo c) {
        if (who instanceof Player) HeldHooks.place((HumanoidModel<?>) (Object) this, HeldHooks.arms(who));
    }
    //?}
}