//? if >=1.8 <1.10 {
package totelumarpinades.registries.old;

import com.google.common.base.Optional;
import net.minecraft.block.properties.IProperty;

public final class OnIProperty {
    private OnIProperty() {
    }

    // A server does not have it until 1.10.
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static Optional parseValue(IProperty of, String value) {
        for (Object v : of.getAllowedValues()) if (of.getName((Comparable) v).equals(value)) return Optional.of(v);
        return Optional.absent();
    }
}
//?}
