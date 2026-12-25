//? if >=1.21.9 {
/*package totelumarpinades.registries.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.ClientAvatarState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import totelumarpinades.registries.impl.client.HeldHooks;

// How much the view sways; before 1.21.9 it is a public field of the player.
@Mixin(ClientAvatarState.class)
abstract class BobMixin {
    @ModifyVariable(method = "updateBob", at = @At("HEAD"), argsOnly = true)
    private float totelumregistries$bob(float value) {
        return Minecraft.getInstance().player != null && (Object) this == Minecraft.getInstance().player.avatarState() ? value * HeldHooks.bobbing() : value;
    }
}
*///?}