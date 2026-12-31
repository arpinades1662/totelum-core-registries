//? if <1.8.8 {
package totelumarpinades.registries.old;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;

public final class OnScaledResolution {
    private OnScaledResolution() {
    }

    public static ScaledResolution make(Minecraft mc) {
        return new ScaledResolution(mc, mc.displayWidth, mc.displayHeight);
    }
}
//?}
