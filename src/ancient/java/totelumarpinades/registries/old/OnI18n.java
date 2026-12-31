//? if <1.9 {
package totelumarpinades.registries.old;

import net.minecraft.client.resources.I18n;

public final class OnI18n {
    private OnI18n() {
    }

    public static boolean hasKey(String key) {
        return !I18n.format(key).equals(key);
    }
}
//?}
