package totelumarpinades.registries.mixin;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import totelumarpinades.registries.impl.PlaceHooks;

//? if <26.3 {
import net.minecraft.world.item.BedItem;
//?}

/** Beds have their own way up to 26.2. */
//? if <26.3 {
@Mixin({BlockItem.class, BedItem.class})
//?} else {
/*@Mixin(BlockItem.class)
*///?}
abstract class BlockItemMixin {
    @Inject(method = "placeBlock", at = @At("HEAD"))
    private void totelumregistries$place(BlockPlaceContext context, BlockState state, CallbackInfoReturnable<Boolean> c) {
        PlaceHooks.place(context, state);
    }
}
