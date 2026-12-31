//? if >=1.9 <1.10 {
package totelumarpinades.registries.old;

import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.BlockStateContainer;

public final class OnBlockStateContainer {
    private OnBlockStateContainer() {
    }

    public static IProperty<?> getProperty(BlockStateContainer all, String name) {
        for (IProperty<?> p : all.getProperties()) if (p.getName().equals(name)) return p;
        return null;
    }
}
//?}
