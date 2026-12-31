package totelumarpinades.registries.mixin;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.inventory.InventoryMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import totelumarpinades.registries.impl.client.CanvasImpl;
import totelumarpinades.registries.impl.client.ClientHooks;

//? if >=26.1 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
*///?} elif >=1.20 {
import net.minecraft.client.gui.GuiGraphics;
//?} elif >=1.16 {
/*import com.mojang.blaze3d.vertex.PoseStack;
*///?}

/** Under the items of the survival inventory, right after its picture. */
@Mixin(InventoryScreen.class)
abstract class InventoryMixin extends AbstractContainerScreen<InventoryMenu> {
    private InventoryMixin() {
        super(null, null, null);
    }

    //? if >=26.4 {
    /*@Inject(method = "extractBackground", at = @At("TAIL"))
    private void totelumregistries$inventory(GuiGraphicsExtractor g, CallbackInfo c) {
        ClientHooks.inventory(new CanvasImpl(g), leftPos, topPos, g.mouseX(), g.mouseY());
    }
    *///?} elif >=26.1 {
    /*@Inject(method = "extractBackground", at = @At("TAIL"))
    private void totelumregistries$inventory(GuiGraphicsExtractor g, int mouseX, int mouseY, float partial, CallbackInfo c) {
        ClientHooks.inventory(new CanvasImpl(g), leftPos, topPos, mouseX, mouseY);
    }
    *///?} elif >=1.20 {
    @Inject(method = "renderBg", at = @At("TAIL"))
    private void totelumregistries$inventory(GuiGraphics g, float partial, int mouseX, int mouseY, CallbackInfo c) {
        ClientHooks.inventory(new CanvasImpl(g), leftPos, topPos, mouseX, mouseY);
    }
    //?} elif <1.16 {
    /*@Inject(method = "renderBg", at = @At("TAIL"))
    private void totelumregistries$inventory(float partial, int mouseX, int mouseY, CallbackInfo c) {
        ClientHooks.inventory(new CanvasImpl(), leftPos, topPos, mouseX, mouseY);
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void totelumregistries$tooltip(int mouseX, int mouseY, float partial, CallbackInfo c) {
        CanvasImpl.late(mouseX, mouseY);
    }
    *///?} else {
    /*@Inject(method = "renderBg", at = @At("TAIL"))
    private void totelumregistries$inventory(PoseStack g, float partial, int mouseX, int mouseY, CallbackInfo c) {
        ClientHooks.inventory(new CanvasImpl(g), leftPos, topPos, mouseX, mouseY);
    }
    *///?}

    //? if >=1.16 && <1.19.4 {
    /*@Inject(method = "render", at = @At("TAIL"))
    private void totelumregistries$tooltip(PoseStack g, int mouseX, int mouseY, float partial, CallbackInfo c) {
        CanvasImpl.late(g, mouseX, mouseY);
    }
    *///?}
}