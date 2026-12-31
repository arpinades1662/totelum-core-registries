//? if <1.10.2 {
package totelumarpinades.registries.old;

import net.minecraftforge.fml.common.LoadController;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.ModContainer;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

public final class OnLoader {
    private OnLoader() {
    }

    public static void setActiveModContainer(Loader loader, ModContainer mod) {
        LoadController all = ReflectionHelper.getPrivateValue(Loader.class, loader, "modController");
        ReflectionHelper.setPrivateValue(LoadController.class, all, mod, "activeContainer");
    }
}
//?}
