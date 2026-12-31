package totelumarpinades.registries.impl.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import totelumarpinades.registries.api.ItemRef;
import totelumarpinades.registries.api.client.Canvas;
import totelumarpinades.registries.impl.Ids;

//? if >=26.1 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
*///?} elif >=1.20 {
import net.minecraft.client.gui.GuiGraphics;
//?} else {
/*import net.minecraft.client.gui.GuiComponent;
*///?}
//? if >=1.16 && <1.20 {
/*import com.mojang.blaze3d.vertex.PoseStack;
*///?}
//? if <1.21.2 {
import com.mojang.blaze3d.systems.RenderSystem;
//?}
//? if >=1.17 && <1.20 {
/*import net.minecraft.client.renderer.GameRenderer;
*///?}
//? if >=26.4 {
/*import net.minecraft.client.gui.GuiPipeline;
*///?} elif >=1.21.6 {
/*import net.minecraft.client.renderer.RenderPipelines;
*///?} elif >=1.21.2 {
/*import net.minecraft.client.renderer.RenderType;
*///?}

/** The drawing calls of each version: PoseStack up to 1.19.4, GuiGraphics from 1.20 and GuiGraphicsExtractor from 26.1. */
public final class CanvasImpl implements Canvas {
    /** Enough bands for a smooth gradient without filling the screen with calls. */
    private static final int BANDS = 32;

    private final Minecraft mc = Minecraft.getInstance();
    //? if >=26.1 {
    /*private final GuiGraphicsExtractor g;

    public CanvasImpl(GuiGraphicsExtractor g) {
        this.g = g;
    }
    *///?} elif >=1.20 {
    private final GuiGraphics g;

    public CanvasImpl(GuiGraphics g) {
        this.g = g;
    }
    //?} elif >=1.16 {
    /*private final PoseStack g;

    public CanvasImpl(PoseStack g) {
        this.g = g;
    }
    *///?}

    @Override
    public int width() {
        return mc.getWindow().getGuiScaledWidth();
    }

    @Override
    public int height() {
        return mc.getWindow().getGuiScaledHeight();
    }

    @Override
    public int scale() {
        return Math.max(1, (int) mc.getWindow().getGuiScale());
    }

    @Override
    public void fill(int x, int y, int width, int height, int argb) {
        //? if >=1.20 {
        g.fill(x, y, x + width, y + height, argb);
        //?} else {
        /*GuiComponent.fill(g, x, y, x + width, y + height, argb);
        *///?}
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

    private Font font() {
        return mc.font;
    }

    @Override
    public void text(String text, int x, int y, int argb, boolean shadow) {
        // Up to 1.21.5 the game takes a color that can hardly be seen for a solid one.
        if ((argb & 0xFC000000) == 0) return;
        //? if >=26.1 {
        /*g.text(font(), text, x, y, argb, shadow);
        *///?} elif >=1.20 {
        g.drawString(font(), text, x, y, argb, shadow);
        //?} else {
        /*if (shadow) font().drawShadow(g, text, x, y, argb);
        else font().draw(g, text, x, y, argb);
        *///?}
    }

    @Override
    public int textWidth(String text) {
        return font().width(text);
    }

    @Override
    public String translate(String key, Object... args) {
        return I18n.get(key, args);
    }

    @Override
    public void image(String texture, int x, int y, int width, int height, float u, float v, int regionWidth, int regionHeight, int textureWidth, int textureHeight) {
        ResourceLocation id = Ids.of(texture);
        //? if >=26.4 {
        /*g.blit(GuiPipeline.TEXTURED, id, x, y, u, v, width, height, regionWidth, regionHeight, textureWidth, textureHeight);
        *///?} elif >=1.21.6 {
        /*g.blit(RenderPipelines.GUI_TEXTURED, id, x, y, u, v, width, height, regionWidth, regionHeight, textureWidth, textureHeight);
        *///?} elif >=1.21.2 {
        /*g.blit(RenderType::guiTextured, id, x, y, u, v, width, height, regionWidth, regionHeight, textureWidth, textureHeight);
        *///?} elif >=1.20 {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        g.blit(id, x, y, width, height, u, v, regionWidth, regionHeight, textureWidth, textureHeight);
        //?} elif >=1.17 {
        /*RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderColor(1, 1, 1, 1);
        RenderSystem.setShaderTexture(0, id);
        RenderSystem.enableBlend();
        GuiComponent.blit(g, x, y, width, height, u, v, regionWidth, regionHeight, textureWidth, textureHeight);
        *///?} else {
        /*mc.getTextureManager().bind(id);
        RenderSystem.color4f(1, 1, 1, 1);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        GuiComponent.blit(g, x, y, width, height, u, v, regionWidth, regionHeight, textureWidth, textureHeight);
        *///?}
    }

    @Override
    public void tooltip(java.util.List<String> lines) {
        //? if >=26.2 {
        /*if (mc.gui.screen() == null || lines.isEmpty()) return;
        *///?} else {
        if (mc.screen == null || lines.isEmpty()) return;
        //?}
        //? if >=1.16.2 {
        java.util.List<net.minecraft.util.FormattedCharSequence> all = new java.util.ArrayList<>();
        for (String l : lines) all.add(totelumarpinades.registries.impl.Texts.plain(l).getVisualOrderText());
        //?} elif >=1.16 {
        /*java.util.List<net.minecraft.network.chat.FormattedText> all = new java.util.ArrayList<>();
        for (String l : lines) all.add(totelumarpinades.registries.impl.Texts.plain(l));
        *///?} else {
        /*java.util.List<String> all = new java.util.ArrayList<>(lines);
        *///?}
        //? if >=1.21.6 {
        /*g.setTooltipForNextFrame(font(), all, (int) mc.mouseHandler.getScaledXPos(mc.getWindow()), (int) mc.mouseHandler.getScaledYPos(mc.getWindow()));
        *///?} elif >=1.19.4 {
        mc.screen.setTooltipForNextRenderPass(all);
        //?} else {
        /*waiting = all;
        *///?}
    }

    //? if <1.19.4 {
    /*//? if >=1.16.2 {
    private static java.util.List<net.minecraft.util.FormattedCharSequence> waiting;
    //?} elif >=1.16 {
    /^private static java.util.List<net.minecraft.network.chat.FormattedText> waiting;
    ^///?} else {
    /^private static java.util.List<String> waiting;
    ^///?}

    // These versions do not keep it for the end of the drawing: what came later would cover it.
    //? if >=1.16 {
    public static void late(PoseStack g, int mouseX, int mouseY) {
    //?} else {
    /^public static void late(int mouseX, int mouseY) {
    ^///?}
        Minecraft mc = Minecraft.getInstance();
        if (waiting != null && mc.screen != null) mc.screen.renderTooltip(g, waiting, mouseX, mouseY);
        waiting = null;
    }
    *///?}

    @Override
    public void item(String id, int x, int y) {
        ItemStack stack = (ItemStack) ItemRef.of(id, 1).raw();
        if (stack.isEmpty()) return;
        //? if >=26.1 {
        /*g.item(stack, x, y);
        *///?} elif >=1.20 {
        g.renderItem(stack, x, y);
        //?} elif >=1.19.4 {
        /*mc.getItemRenderer().renderAndDecorateItem(g, stack, x, y);
        *///?} else {
        /*mc.getItemRenderer().renderAndDecorateItem(stack, x, y);
        *///?}
    }
}