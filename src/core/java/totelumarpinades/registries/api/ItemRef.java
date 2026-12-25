package totelumarpinades.registries.api;

/** A stack of items, the same in every version. Changes apply to the real stack. */
public interface ItemRef {
    /** A new stack. Empty if this version of the game does not have the item. */
    static ItemRef of(String id, int count) {
        return totelumarpinades.registries.internal.Bridge.get().newStack(id, count);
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

    /** The native stack. */
    Object raw();
}
