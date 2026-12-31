//? if fabric && (<1.14.4 || (>=1.15 && <1.15.2) || (>=1.16 && <1.16.1)) {
/*package totelumarpinades.registries.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import totelumarpinades.registries.impl.EntityHooks;

// Where the later Fabric API tells it.
@Mixin(ServerLevel.class)
abstract class JoinMixin {
    @Inject(method = "add", at = @At("TAIL"))
    private void totelumregistries$joined(Entity e, CallbackInfo c) {
        EntityHooks.joined(e);
    }
}
*///?}
