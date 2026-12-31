//? if >=1.8 <1.9 {
package totelumarpinades.registries.old;

import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.BlockState;

public final class OnBlockState {
    private OnBlockState() {
    }

    public static IProperty getProperty(BlockState all, String name) {
        for (Object p : all.getProperties()) if (((IProperty) p).getName().equals(name)) return (IProperty) p;
        return null;
    }
}
//?}
