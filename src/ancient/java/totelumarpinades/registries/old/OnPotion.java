//? if <1.9 {
package totelumarpinades.registries.old;

import net.minecraft.potion.Potion;

import java.util.Arrays;
import java.util.List;

public final class OnPotion {
    // Until 1.9 they only had a number, and until 1.8 not even these names.
    private static final List<String> NAMES = Arrays.asList(("none speed slowness haste mining_fatigue strength instant_health instant_damage jump_boost nausea regeneration "
            + "resistance fire_resistance water_breathing invisibility blindness night_vision hunger weakness poison wither health_boost absorption saturation").split(" "));

    private OnPotion() {
    }

    /** Null if there is none. */
    public static Potion byName(String id) {
        int at = NAMES.indexOf(id.startsWith("minecraft:") ? id.substring(10) : id);
        if (at > 0) return Potion.potionTypes[at];
        for (Potion p : Potion.potionTypes) if (p != null && p.getName().equals(id)) return p;
        return /*? if >=1.8 {*/Potion.getPotionFromResourceLocation(id)/*?} else {*//*null*//*?}*/;
    }
}
//?}
