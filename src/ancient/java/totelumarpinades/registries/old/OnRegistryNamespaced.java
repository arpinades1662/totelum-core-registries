//? if <1.8 {
package totelumarpinades.registries.old;

import net.minecraft.util.registry.RegistryNamespaced;

public final class OnRegistryNamespaced {
    private OnRegistryNamespaced() {
    }

    // The names were plain texts.
    public static Object getObject(RegistryNamespaced all, Object name) {
        return all.getObject(String.valueOf(name));
    }
}
//?}
