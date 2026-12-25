package totelumarpinades.registries.impl.client;

import net.minecraft.client.gui.screens.Screen;
import totelumarpinades.registries.api.client.UiScreen;
import totelumarpinades.registries.impl.Texts;

//? if >=26.1 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
*///?} elif >=1.20 {
import net.minecraft.client.gui.GuiGraphics;
//?} else {
/*import com.mojang.blaze3d.vertex.PoseStack;
*///?}
//? if >=1.21.9 {
/*import net.minecraft.client.input.MouseButtonEvent;
*///?}

/** The Minecraft screen that carries a {@link UiScreen}. The background is up to the screen itself. */
public final class HostScreen extends Screen {
    private final UiScreen ui;

    public HostScreen(UiScreen ui) {
        super(Texts.translated(ui.titleKey()));
        this.ui = ui;
    }

    @Override
    protected void init() {
        ui.resize(width, height);
    }

    @Override
    public void tick() {
        ui.tick();
    }

    @Override
    public void removed() {
        ui.closed();
    }

    @Override
    public boolean isPauseScreen() {
        return ui.pausesGame();
    }

    //? if >=26.4 {
    /*@Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        ui.draw(new CanvasImpl(g), g.mouseX(), g.mouseY(), minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(false));
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g) {
    }
    *///?} elif >=26.1 {
    /*@Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        ui.draw(new CanvasImpl(g), mouseX, mouseY, partialTick);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
    }
    *///?} elif >=1.20 {
    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        ui.draw(new CanvasImpl(g), mouseX, mouseY, partialTick);
    }
    //?} else {
    /*@Override
    public void render(PoseStack pose, int mouseX, int mouseY, float partialTick) {
        ui.draw(new CanvasImpl(pose), mouseX, mouseY, partialTick);
    }
    *///?}

    //? if >=1.20.2 && <26.1 {
    /*@Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
    }
    *///?}

    //? if >=26.3 {
    /*// Minecraft counts the buttons from 1 since 26.3: left, middle, right. UiScreen keeps 0 left, 1 right, 2 middle.
    private static int button(int raw) {
        return raw == 1 ? 0 : raw == 3 ? 1 : raw == 2 ? 2 : raw - 1;
    }
    *///?} elif >=1.21.9 {
    /*private static int button(int raw) {
        return raw;
    }
    *///?}

    //? if >=1.21.9 {
    /*@Override
    public boolean mouseClicked(MouseButtonEvent e, boolean doubleClick) {
        return ui.click(e.x(), e.y(), button(e.button()));
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent e, double dx, double dy) {
        return ui.drag(e.x(), e.y(), button(e.button()), dx, dy);
    }
    *///?} else {
    @Override
    public boolean mouseClicked(double x, double y, int button) {
        return ui.click(x, y, button);
    }

    @Override
    public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        return ui.drag(x, y, button, dx, dy);
    }
    //?}

    //? if >=1.20.2 {
    /*@Override
    public boolean mouseScrolled(double x, double y, double sideways, double amount) {
        return ui.scroll(x, y, amount);
    }
    *///?} else {
    @Override
    public boolean mouseScrolled(double x, double y, double amount) {
        return ui.scroll(x, y, amount);
    }
    //?}
}