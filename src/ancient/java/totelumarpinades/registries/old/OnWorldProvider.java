//? if <1.9 {
package totelumarpinades.registries.old;

import net.minecraft.world.WorldProvider;

public final class OnWorldProvider {
    private OnWorldProvider() {
    }

    public static int getDimension(WorldProvider p) {
        return p./*? if >=1.8 {*/getDimensionId()/*?} else {*//*dimensionId*//*?}*/;
    }
}
//?}
