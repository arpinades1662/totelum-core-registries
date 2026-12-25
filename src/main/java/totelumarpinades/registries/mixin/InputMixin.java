package totelumarpinades.registries.mixin;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.player.KeyboardInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import totelumarpinades.registries.impl.client.HeldHooks;

/** An item in the hand can keep the player from running or walking. */
@Mixin(KeyboardInput.class)
abstract class InputMixin {
    @Redirect(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/KeyMapping;isDown()Z"))
    private boolean totelumregistries$down(KeyMapping key) {
        return key.isDown() && HeldHooks.allows(key);
    }
}