package totelumarpinades.registries.api;

import java.util.UUID;
import java.util.function.Predicate;

/** A player, the same in every version. */
public interface PlayerRef {
    String name();

    UUID uuid();

    /** Shows plain text in the chat. */
    void sendMessage(String text);

    /** Shows a translated line in the chat. */
    void sendTranslated(String key, Object... args);

    /** What the player holds in the main hand. Never null. */
    ItemRef mainHand();

    /** True if the player does not spend items, as in creative mode. */
    boolean hasInfiniteItems();

    /** Watching without a body. */
    boolean isSpectator();

    /** How many of this item are in the main inventory, hotbar included. */
    default int countItem(String id) {
        return countItems(id::equals);
    }

    /** Takes the items only if there are enough. Returns false, and takes nothing, if not. */
    default boolean takeItem(String id, int amount) {
        return takeItems(id::equals, amount);
    }

    /** Like {@link #countItem}, with every item whose id is accepted: any planks, for example. */
    int countItems(Predicate<String> ids);

    boolean takeItems(Predicate<String> ids, int amount);

    /** The player as an entity: position, health, world. */
    EntityRef entity();

    /** Gives a stack; what does not fit is dropped at the player's feet. */
    void give(ItemRef stack);

    /** The native player object. */
    Object raw();
}