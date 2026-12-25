package totelumarpinades.registries.impl.client;

import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Mouse;
import totelumarpinades.registries.api.client.UiScreen;

import java.io.IOException;

/** The Minecraft screen that carries a {@link UiScreen}. */
final class HostScreen extends GuiScreen {
    private final UiScreen ui;
    private int lastX;
    private int lastY;

    HostScreen(UiScreen ui) {
        this.ui = ui;
    }

    @Override
    public void initGui() {
        ui.resize(width, height);
    }

    @Override
    public void updateScreen() {
        ui.tick();
    }

    @Override
    public void onGuiClosed() {
        ui.closed();
    }

    @Override
    public boolean doesGuiPauseGame() {
        return ui.pausesGame();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTick) {
        ui.draw(new CanvasImpl(), mouseX, mouseY, partialTick);
    }

    @Override
    protected void mouseClicked(int x, int y, int button) {
        lastX = x;
        lastY = y;
        ui.click(x, y, button);
    }

    @Override
    protected void mouseClickMove(int x, int y, int button, long since) {
        ui.drag(x, y, button, x - lastX, y - lastY);
        lastX = x;
        lastY = y;
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0) ui.scroll(Mouse.getEventX() * width / (double) mc.displayWidth, height - Mouse.getEventY() * height / (double) mc.displayHeight - 1, wheel / 120.0);
    }
}