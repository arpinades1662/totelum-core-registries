//? if <1.9 {
package totelumarpinades.registries.old;

import net.minecraft.stats.StatBase;
import net.minecraft.stats.StatList;

public final class OnStatList {
    private OnStatList() {
    }

    public static StatBase PLAY_ONE_MINUTE() {
        return StatList.minutesPlayedStat;
    }
}
//?}
