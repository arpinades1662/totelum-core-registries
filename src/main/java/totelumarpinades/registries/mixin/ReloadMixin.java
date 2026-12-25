package totelumarpinades.registries.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import totelumarpinades.registries.impl.client.ClientHooks;

import java.util.concurrent.CompletableFuture;

@Mixin(Minecraft.class)
abstract class ReloadMixin {
    @Inject(method = "reloadResourcePacks()Ljava/util/concurrent/CompletableFuture;", at = @At("RETURN"))
    private void totelumregistries$reloaded(CallbackInfoReturnable<CompletableFuture<Void>> c) {
        c.getReturnValue().thenRun(ClientHooks::reloaded);
    }
}
