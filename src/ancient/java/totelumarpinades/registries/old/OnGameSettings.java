//? if <1.8.8 {
package totelumarpinades.registries.old;

import net.minecraft.client.settings.GameSettings;

public final class OnGameSettings {
    private OnGameSettings() {
    }

    // It was not apart yet.
    public static boolean entityShadows(GameSettings all) {
        return all.fancyGraphics;
    }
}
//?}
