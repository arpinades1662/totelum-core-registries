package totelumarpinades.registries.mixin;

import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import totelumarpinades.registries.impl.client.HeldHooks;

//? if >=26.3 {
/*import net.minecraft.client.player.FirstPersonHandsAndItems;
*///?} else {
import net.minecraft.client.renderer.ItemInHandRenderer;
//?}

/** The hand goes down and up when the data of its item changes, which for a gun is every shot. */
//? if >=26.3 {
/*@Mixin(FirstPersonHandsAndItems.class)
*///?} else {
@Mixin(ItemInHandRenderer.class)
//?}
abstract class HandMixin {
    @Shadow
    private ItemStack mainHandItem;

    @Inject(method = "tick", at = @At("HEAD"))
    private void totelumregistries$keep(CallbackInfo c) {
        ItemStack now = HeldHooks.sameItem(mainHandItem);
        if (now != null) mainHandItem = now;
    }
}