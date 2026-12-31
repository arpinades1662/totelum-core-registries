//? if <1.12 {
package net.minecraftforge.client.event;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraftforge.fml.common.eventhandler.Event;

/** That of 1.12.2. The library sends it when the screen is complete, a little later than there. */
public class GuiContainerEvent extends Event {
    private final GuiContainer guiContainer;

    public GuiContainerEvent(GuiContainer guiContainer) {
        this.guiContainer = guiContainer;
    }

    public GuiContainer getGuiContainer() {
        return guiContainer;
    }

    public static class DrawForeground extends GuiContainerEvent {
        private final int mouseX;
        private final int mouseY;

        public DrawForeground(GuiContainer guiContainer, int mouseX, int mouseY) {
            super(guiContainer);
            this.mouseX = mouseX;
            this.mouseY = mouseY;
        }

        public int getMouseX() {
            return mouseX;
        }

        public int getMouseY() {
            return mouseY;
        }
    }
}
//?}
