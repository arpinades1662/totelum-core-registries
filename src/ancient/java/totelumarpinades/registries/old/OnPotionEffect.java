//? if <1.8 {
package totelumarpinades.registries.old;

import net.minecraft.potion.PotionEffect;

public final class OnPotionEffect {
    private OnPotionEffect() {
    }

    // They always have particles.
    public static PotionEffect make(int id, int ticks, int level, boolean ambient, boolean particles) {
        return new PotionEffect(id, ticks, level, ambient);
    }
}
//?}
