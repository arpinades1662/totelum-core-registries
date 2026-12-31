//? if <1.9 {
package totelumarpinades.registries.old;

import net.minecraft.util.DamageSource;

public final class OnDamageSource {
    private OnDamageSource() {
    }

    // Nothing breathes yet.
    public static DamageSource DRAGON_BREATH() {
        return null;
    }

    //? if <1.8 {
    // The lightning only burns.
    public static DamageSource LIGHTNING_BOLT() {
        return null;
    }
    //?}
}
//?}
