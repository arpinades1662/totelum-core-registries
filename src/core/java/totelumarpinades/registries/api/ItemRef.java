package totelumarpinades.registries.api;

/** A stack of items, the same in every version. Changes apply to the real stack. */
public interface ItemRef {
    /** A new stack. Empty if this version of the game does not have the item. */
    static ItemRef of(String id, int count) {
        return totelumarpinades.registries.internal.Bridge.get().newStack(id, count);
    }

    /** The one of a native stack, such as those that other mods give. @since 1.3.0 */
    static ItemRef wrap(Object nativeStack) {
        return totelumarpinades.registries.internal.Bridge.get().wrapStack(nativeStack);
    }

    /** For example "minecraft:iron_ingot"; "minecraft:air" when empty. */
    String id();

    int count();

    boolean isEmpty();

    /** Removes items from the stack. */
    void shrink(int amount);

    /** Text saved in the item under this key, or an empty string. */
    String data(String key);

    /** Saves a text in the item, sent to the clients by the game itself. An empty value removes the key. */
    void setData(String key, String value);

    /**
     * Enchants it as the table would at a level: 5 is poor and 40 very good. Only with what the game gives in chests.
     *
     * @since 1.3.0
     */
    default void enchant(WorldRef world, int level) {
    }

    /** If its item is in a tag, such as "minecraft:swords". In 1.12.2 there are no tags: always false. @since 1.3.0 */
    default boolean isIn(String tag) {
        return false;
    }

    /** The native stack. */
    Object raw();
}
