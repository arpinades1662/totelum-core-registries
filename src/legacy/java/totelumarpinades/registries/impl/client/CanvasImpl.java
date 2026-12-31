package totelumarpinades.registries.impl.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import totelumarpinades.registries.api.ItemRef;
import totelumarpinades.registries.api.client.Canvas;

final class CanvasImpl implements Canvas {
    private static final int BANDS = 32;

    private final Minecraft mc = Minecraft.getMinecraft();
    private final ScaledResolution size = new ScaledResolution(mc);

    @Override
    public int width() {
        return size.getScaledWidth();
    }

    @Override
    public int height() {
        return size.getScaledHeight();
    }

    @Override
    public int scale() {
        return size.getScaleFactor();
    }

    @Override
    public void fill(int x, int y, int width, int height, int argb) {
        Gui.drawRect(x, y, x + width, y + height, argb);
        GlStateManager.color(1, 1, 1, 1);
    }

    @Override
    public void gradient(int x, int y, int width, int height, int topArgb, int bottomArgb) {
        int bands = Math.min(BANDS, height);
        for (int i = 0; i < bands; i++) {
            int from = height * i / bands, to = height * (i + 1) / bands;
            fill(x, y + from, width, to - from, mix(topArgb, bottomArgb, bands == 1 ? 0 : i / (float) (bands - 1)));
        }
    }

    private static int mix(int a, int b, float t) {
        int out = 0;
        for (int shift = 0; shift < 32; shift += 8) {
            int from = a >>> shift & 255, to = b >>> shift & 255;
            out |= Math.round(from + (to - from) * t) << shift;
        }
        return out;
    }

    @Override
    public void text(String text, int x, int y, int argb, boolean shadow) {
        // The game takes a color that can hardly be seen for a solid one.
        if ((argb & 0xFC000000) == 0) return;
        GlStateManager.enableBlend();
        mc.fontRenderer.drawString(text, x, y, argb, shadow);
        GlStateManager.color(1, 1, 1, 1);
    }

    @Override
    public int textWidth(String text) {
        return mc.fontRenderer.getStringWidth(text);
    }

    @Override
    public String translate(String key, Object... args) {
        return ClientBridgeImpl.text(key, args);
    }

    @Override
    public void image(String texture, int x, int y, int width, int height, float u, float v, int regionWidth, int regionHeight, int textureWidth, int textureHeight) {
        mc.getTextureManager().bindTexture(new ResourceLocation(texture));
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.enableBlend();
        Sheets.usualBlend();
        Gui.drawScaledCustomSizeModalRect(x, y, u, v, regionWidth, regionHeight, width, height, textureWidth, textureHeight);
    }

    private static java.util.List<String> waiting;

    @Override
    public void tooltip(java.util.List<String> lines) {
        if (mc.currentScreen != null && !lines.isEmpty()) waiting = lines;
    }

    /** When the screen has been drawn: what came later would cover it. */
    static void late(net.minecraft.client.gui.GuiScreen screen, int mouseX, int mouseY) {
        if (waiting != null) {
            //? if >=1.12 {
            screen.drawHoveringText(waiting, mouseX, mouseY);
            //?} else if >=1.8.9 {
            /*net.minecraftforge.fml.client.config.GuiUtils.drawHoveringText(waiting, mouseX, mouseY, screen.width, screen.height, -1, Minecraft.getMinecraft().fontRenderer);
            *///?} else {
            /*Tips.draw(waiting, mouseX, mouseY, screen.width, screen.height);
            *///?}
            GlStateManager.disableLighting();
        }
        waiting = null;
    }

    @Override
    public void item(String id, int x, int y) {
        ItemStack stack = (ItemStack) ItemRef.of(id, 1).raw();
        if (stack.isEmpty()) return;
        GlStateManager.enableRescaleNormal();
        GlStateManager.enableDepth();
        RenderHelper.enableGUIStandardItemLighting();
        /*? if >=1.8 {*/mc.getRenderItem().renderItemAndEffectIntoGUI(stack, x, y);/*?} else {*//*net.minecraft.client.renderer.RenderItem.getInstance().renderItemAndEffectIntoGUI(mc.fontRenderer, mc.getTextureManager(), stack, x, y);*//*?}*/
        RenderHelper.disableStandardItemLighting();
        GlStateManager.disableDepth();
        GlStateManager.disableRescaleNormal();
        GlStateManager.disableLighting();
    }
}