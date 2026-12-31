//? if <1.8.9 {
package totelumarpinades.registries.impl.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;

import java.util.ArrayList;
import java.util.List;

/** The box with text beside the mouse, which until 1.8.9 only the screens of the game know how to draw. */
final class Tips extends Gui {
    private static final int BACK = 0xF0100010, EDGE = 0x505000FF, FAINT = 0x5028007F;

    static void draw(List<String> text, int mouseX, int mouseY, int width, int height) {
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        int wide = 0;
        for (String l : text) wide = Math.max(wide, font.getStringWidth(l));
        List<String> lines = text;
        // On neither side is there room for it.
        int most = Math.max(mouseX - 16, width - mouseX - 16);
        if (wide > most) {
            lines = new ArrayList<>();
            wide = 0;
            for (String l : text) for (Object part : font.listFormattedStringToWidth(l, Math.max(40, most))) {
                lines.add((String) part);
                wide = Math.max(wide, font.getStringWidth((String) part));
            }
        }
        int x = mouseX + 12, high = lines.size() * 10 - (lines.size() == 1 ? 2 : 0);
        if (x + wide + 4 > width) x = Math.max(4, mouseX - 16 - wide);
        int y = Math.max(4, Math.min(mouseY - 12, height - high - 6));
        GlStateManager.disableRescaleNormal();
        RenderHelper.disableStandardItemLighting();
        GlStateManager.disableLighting();
        GlStateManager.disableDepth();
        new Tips().box(x, y, x + wide, y + high);
        for (int i = 0; i < lines.size(); i++) font.drawStringWithShadow(lines.get(i), x, y + (i == 0 ? 0 : 2 + i * 10), -1);
        GlStateManager.enableLighting();
        GlStateManager.enableDepth();
        RenderHelper.enableStandardItemLighting();
        GlStateManager.enableRescaleNormal();
    }

    private void box(int x, int y, int right, int bottom) {
        zLevel = 300;
        drawGradientRect(x - 3, y - 4, right + 3, bottom + 4, BACK, BACK);
        drawGradientRect(x - 4, y - 3, x - 3, bottom + 3, BACK, BACK);
        drawGradientRect(right + 3, y - 3, right + 4, bottom + 3, BACK, BACK);
        drawGradientRect(x - 3, y - 2, x - 2, bottom + 2, EDGE, FAINT);
        drawGradientRect(right + 2, y - 2, right + 3, bottom + 2, EDGE, FAINT);
        drawGradientRect(x - 3, y - 3, right + 3, y - 2, EDGE, EDGE);
        drawGradientRect(x - 3, bottom + 2, right + 3, bottom + 3, FAINT, FAINT);
    }
}
//?}
