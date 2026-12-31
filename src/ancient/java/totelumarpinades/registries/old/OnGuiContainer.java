//? if <1.11 {
package totelumarpinades.registries.old;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

import java.lang.reflect.Field;

public final class OnGuiContainer {
    private static final Field LEFT = ReflectionHelper.findField(GuiContainer.class, "field_147003_i", "guiLeft"), TOP = ReflectionHelper.findField(GuiContainer.class, "field_147009_r", "guiTop");

    private OnGuiContainer() {
    }

    private static int get(Field f, GuiContainer from) {
        try {
            return f.getInt(from);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    public static int getGuiLeft(GuiContainer screen) {
        return get(LEFT, screen);
    }

    public static int getGuiTop(GuiContainer screen) {
        return get(TOP, screen);
    }
}
//?}
