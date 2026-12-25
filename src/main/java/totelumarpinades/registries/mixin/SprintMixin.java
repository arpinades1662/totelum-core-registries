package totelumarpinades.registries.mixin;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import totelumarpinades.registries.api.client.HeldControl;
import totelumarpinades.registries.impl.client.HeldHooks;

/** Running also starts with a double tap: this covers every way. */
@Mixin(LivingEntity.class)
abstract class SprintMixin {
    @ModifyVariable(method = "setSprinting", at = @At("HEAD"), argsOnly = true)
    private boolean totelumregistries$sprint(boolean value) {
        return value && (!HeldHooks.isLocal(this) || HeldHooks.movement() == HeldControl.Movement.FREE);
    }
}