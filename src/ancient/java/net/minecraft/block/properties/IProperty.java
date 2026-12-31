//? if <1.8 {
package net.minecraft.block.properties;

import com.google.common.base.Optional;

import java.util.Collection;

/** What tells some of the metadata of a block from the others. */
public interface IProperty<T extends Comparable<T>> {
    String getName();

    Collection<T> getAllowedValues();

    Class<T> getValueClass();

    Optional<T> parseValue(String value);

    String getName(T value);
}
//?}
