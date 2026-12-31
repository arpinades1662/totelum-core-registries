//? if <1.12 {
package totelumarpinades.registries.impl.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.RenderItem;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.GuiContainerEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

import java.lang.reflect.Method;
import java.util.Set;

/**
 * Until 1.11.2 nobody tells when a screen with slots has drawn what it has over them. The event is sent when it is complete,
 * and what has to be over everything, which is what the mouse carries or the text of the slot under it, is drawn again.
 */
final class Foregrounds {
    private static final Method TEXT = ReflectionHelper.findMethod(GuiScreen.class, null, new String[]{"renderToolTip", "func_146285_a"}, ItemStack.class, int.class, int.class);

    private Foregrounds() {
    }

    static void send(GuiScreen screen, int mouseX, int mouseY) {
        if (!(screen instanceof GuiContainer)) return;
        GuiContainer g = (GuiContainer) screen;
        Minecraft mc = Minecraft.getMinecraft();
        GlStateManager.pushMatrix();
        GlStateManager.translate(g.getGuiLeft(), g.getGuiTop(), 0);
        GlStateManager.color(1, 1, 1, 1);
        RenderHelper.disableStandardItemLighting();
        MinecraftForge.EVENT_BUS.post(new GuiContainerEvent.DrawForeground(g, mouseX, mouseY));
        GlStateManager.popMatrix();
        ItemStack carried = mc.player.inventory.getItemStack();
        if (!carried.isEmpty()) carried(mc, g, carried, mouseX, mouseY);
        else text(g, mouseX, mouseY);
        GlStateManager.enableLighting();
        GlStateManager.enableDepth();
        RenderHelper.enableStandardItemLighting();
    }

    private static void carried(Minecraft mc, GuiContainer g, ItemStack stack, int mouseX, int mouseY) {
        String count = null;
        // While it is being shared out, what is left.
        Set<?> among = ReflectionHelper.getPrivateValue(GuiContainer.class, g, "dragSplittingSlots", "field_147008_s");
        if (ReflectionHelper.<Boolean, GuiContainer>getPrivateValue(GuiContainer.class, g, "dragSplitting", "field_147007_t") && among.size() > 1) {
            int left = ReflectionHelper.<Integer, GuiContainer>getPrivateValue(GuiContainer.class, g, "dragSplittingRemnant", "field_146996_I");
            stack = stack.copy();
            stack.setCount(Math.max(1, left));
            if (left <= 0) count = "\u00a7e0";
        }
        RenderHelper.enableGUIStandardItemLighting();
        GlStateManager.pushMatrix();
        GlStateManager.translate(0, 0, 32);
        GlStateManager.enableRescaleNormal();
        GlStateManager.enableDepth();
        RenderItem r = /*? if >=1.8 {*/mc.getRenderItem()/*?} else {*//*RenderItem.getInstance()*//*?}*/;
        r.zLevel = 200;
        r.renderItemAndEffectIntoGUI(/*? if <1.8 {*/mc.fontRenderer, mc.getTextureManager(), /*?}*/stack, mouseX - 8, mouseY - 8);
        r.renderItemOverlayIntoGUI(mc.fontRenderer, /*? if <1.8 {*/mc.getTextureManager(), /*?}*/stack, mouseX - 8, mouseY - 8, count);
        r.zLevel = 0;
        GlStateManager.popMatrix();
    }

    private static void text(GuiContainer g, int mouseX, int mouseY) {
        Slot under = /*? if >=1.8 {*/g.getSlotUnderMouse()/*?} else {*//*ReflectionHelper.getPrivateValue(GuiContainer.class, g, "theSlot", "field_147006_u")*//*?}*/;
        if (under == null || !under.getHasStack()) return;
        try {
            TEXT.invoke(g, under.getStack(), mouseX, mouseY);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
//?}
