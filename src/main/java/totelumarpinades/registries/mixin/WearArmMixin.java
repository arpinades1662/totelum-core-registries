package totelumarpinades.registries.mixin;

//? if >=1.15 {
import com.mojang.blaze3d.vertex.PoseStack;
import totelumarpinades.registries.impl.client.Sheets;
//?}
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import totelumarpinades.registries.impl.client.Wearing;

//? if >=1.21.9 {
/*import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.resources.ResourceLocation;
*///?} elif >=1.21.2 {
/*import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.resources.ResourceLocation;
*///?} elif <1.15 {
/*import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
*///?} else {
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
//?}

/** The sleeves of the clothes in first person. The game does not show those of the armor. */
//? if >=1.21.9 {
/*@Mixin(AvatarRenderer.class)
abstract class WearArmMixin {
    //? if >=26.4 {
    /^@Inject(method = "submitHand", at = @At("TAIL"))
    ^///?} else {
    @Inject(method = "renderHand", at = @At("TAIL"))
    //?}
    private void totelumregistries$sleeve(PoseStack pose, SubmitNodeCollector nodes, int light, ResourceLocation skin, ModelPart arm, boolean sleeve, CallbackInfo c) {
        Wearing.arm(Minecraft.getInstance().player, arm, arm == ((AvatarRenderer<?>) (Object) this).getModel().rightArm, pose, new Sheets(nodes), light);
    }
}
*///?} elif >=1.21.2 {
/*@Mixin(PlayerRenderer.class)
abstract class WearArmMixin {
    @Inject(method = "renderHand", at = @At("TAIL"))
    private void totelumregistries$sleeve(PoseStack pose, MultiBufferSource buffers, int light, ResourceLocation skin, ModelPart arm, boolean sleeve, CallbackInfo c) {
        Wearing.arm(Minecraft.getInstance().player, arm, arm == ((PlayerRenderer) (Object) this).getModel().rightArm, pose, new Sheets(buffers), light);
    }
}
*///?} elif <1.15 {
/*@Mixin(PlayerRenderer.class)
abstract class WearArmMixin {
    @Inject(method = "renderRightHand", at = @At("TAIL"))
    private void totelumregistries$right(AbstractClientPlayer who, CallbackInfo c) {
        Wearing.arm(who, ((PlayerRenderer) (Object) this).getModel().rightArm, true);
    }

    @Inject(method = "renderLeftHand", at = @At("TAIL"))
    private void totelumregistries$left(AbstractClientPlayer who, CallbackInfo c) {
        Wearing.arm(who, ((PlayerRenderer) (Object) this).getModel().leftArm, false);
    }
}
*///?} else {
@Mixin(PlayerRenderer.class)
abstract class WearArmMixin {
    @Inject(method = "renderHand", at = @At("TAIL"))
    private void totelumregistries$sleeve(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer who, ModelPart arm, ModelPart sleeve, CallbackInfo c) {
        Wearing.arm(who, arm, arm == ((PlayerRenderer) (Object) this).getModel().rightArm, pose, new Sheets(buffers), light);
    }
}
//?}
