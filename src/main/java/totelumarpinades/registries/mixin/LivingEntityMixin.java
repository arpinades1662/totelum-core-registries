package totelumarpinades.registries.mixin;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import totelumarpinades.registries.impl.EntityHooks;

//? if >=1.21.2 {
/*import net.minecraft.server.level.ServerLevel;
*///?}

@Mixin(LivingEntity.class)
abstract class LivingEntityMixin {
    /** The listeners left a hit in nothing. Written and read in the same call. */
    @Unique
    private boolean totelumregistries$cancelled;

    @Unique
    private float totelumregistries$change(DamageSource source, float amount) {
        float left = EntityHooks.hurt((LivingEntity) (Object) this, source, amount);
        totelumregistries$cancelled = amount > 0 && !(left > 0);
        return left;
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void totelumregistries$tick(CallbackInfo c) {
        EntityHooks.tick((LivingEntity) (Object) this);
    }

    @Inject(method = "die", at = @At("HEAD"))
    private void totelumregistries$die(DamageSource source, CallbackInfo c) {
        EntityHooks.die((LivingEntity) (Object) this, source);
    }

    // The order matters: both go at the start, the change first.
    //? if >=1.21.2 {
    /*@ModifyVariable(method = "hurtServer", at = @At("HEAD"), argsOnly = true)
    private float totelumregistries$hurt(float amount, ServerLevel level, DamageSource source) {
        return totelumregistries$change(source, amount);
    }

    @Inject(method = "hurtServer", at = @At("HEAD"), cancellable = true)
    private void totelumregistries$cancel(ServerLevel level, DamageSource source, float amount, CallbackInfoReturnable<Boolean> c) {
        if (totelumregistries$cancelled) c.setReturnValue(false);
    }
    *///?} else {
    @ModifyVariable(method = "hurt", at = @At("HEAD"), argsOnly = true)
    private float totelumregistries$hurt(float amount, DamageSource source) {
        return totelumregistries$change(source, amount);
    }

    @Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
    private void totelumregistries$cancel(DamageSource source, float amount, CallbackInfoReturnable<Boolean> c) {
        if (totelumregistries$cancelled) c.setReturnValue(false);
    }
    //?}

    // Only the loot table: what it carried, such as a saddle or a chest, falls anyway.
    //? if >=1.21.2 {
    /*@Inject(method = "dropFromLootTable(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;Z)V", at = @At("HEAD"), cancellable = true)
    private void totelumregistries$drops(ServerLevel level, DamageSource source, boolean byPlayer, CallbackInfo c) {
        if (EntityHooks.drops((LivingEntity) (Object) this)) c.cancel();
    }
    *///?} else {
    @Inject(method = "dropFromLootTable(Lnet/minecraft/world/damagesource/DamageSource;Z)V", at = @At("HEAD"), cancellable = true)
    private void totelumregistries$drops(DamageSource source, boolean byPlayer, CallbackInfo c) {
        if (EntityHooks.drops((LivingEntity) (Object) this)) c.cancel();
    }
    //?}
}