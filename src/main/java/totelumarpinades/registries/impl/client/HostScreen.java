package totelumarpinades.registries.impl.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.screens.Screen;
import totelumarpinades.registries.api.client.UiScreen;
import totelumarpinades.registries.impl.Texts;

//? if >=26.1 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
*///?} elif >=1.20 {
import net.minecraft.client.gui.GuiGraphics;
//?} elif >=1.16 {
/*import com.mojang.blaze3d.vertex.PoseStack;
*///?}
//? if >=1.21.9 {
/*import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
*///?}

/** The Minecraft screen that carries a {@link UiScreen}. The background is up to the screen itself. What the game gives it when drawing is the time since the last frame, not the part of a tick. */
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
        ui.draw(new CanvasImpl(g), g.mouseX(), g.mouseY(), ClientHooks.partialTick());
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g) {
    }
    *///?} elif >=26.1 {
    /*@Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float sinceLast) {
        ui.draw(new CanvasImpl(g), mouseX, mouseY, ClientHooks.partialTick());
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
    }
    *///?} elif >=1.20 {
    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float sinceLast) {
        ui.draw(new CanvasImpl(g), mouseX, mouseY, ClientHooks.partialTick());
    }
    //?} elif <1.16 {
    /*@Override
    public void render(int mouseX, int mouseY, float sinceLast) {
        ui.draw(new CanvasImpl(), mouseX, mouseY, ClientHooks.partialTick());
        CanvasImpl.late(mouseX, mouseY);
    }
    *///?} else {
    /*@Override
    public void render(PoseStack pose, int mouseX, int mouseY, float sinceLast) {
        ui.draw(new CanvasImpl(pose), mouseX, mouseY, ClientHooks.partialTick());
        //? if <1.19.4 {
        /^CanvasImpl.late(pose, mouseX, mouseY);
        ^///?}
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

    //? if >=1.21.9 {
    /*@Override
    public boolean keyPressed(KeyEvent e) {
        return ui.key(name(InputConstants.getKey(e))) || super.keyPressed(e);
    }
    *///?} else {
    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        return ui.key(name(InputConstants.getKey(key, scan))) || super.keyPressed(key, scan, modifiers);
    }
    //?}

    private static String name(InputConstants.Key key) {
        String n = key.getName();
        return n.startsWith("key.keyboard.") ? n.substring(13) : n;
    }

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