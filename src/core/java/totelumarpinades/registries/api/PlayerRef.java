package totelumarpinades.registries.api;

import java.util.UUID;
import java.util.function.Predicate;

/** A player, the same in every version. */
public interface PlayerRef {
    String name();

    UUID uuid();

    /** Shows plain text in the chat. */
    void sendMessage(String text);

    /** Shows a translated line in the chat. An argument can be a {@link Line}. */
    void sendTranslated(String key, Object... args);

    /** The same, for a moment over the hotbar. @since 1.2.0 */
    void sendHint(String key, Object... args);

    /** What the player holds in the main hand. Never null. */
    ItemRef mainHand();

    /** @since 1.2.0 */
    ItemRef offHand();

    /** What is in one of the nine places of the hotbar, from 0 to 8. @since 1.3.0 */
    default ItemRef hotbar(int place) {
        return ItemRef.of("minecraft:air", 1);
    }

    /** Server only: ticks played in this world, those from before the mod too. @since 1.3.0 */
    default long playedTicks() {
        return 0;
    }

    /** What it is using right now: a spyglass, food, a bow. Never null: empty if nothing. @since 1.2.0 */
    ItemRef inUse();

    /** What it wears. Never null: empty if nothing. @since 1.2.0 */
    default ItemRef worn(WearSlot slot) {
        return ItemRef.of("minecraft:air", 1);
    }

    /** Wears out the tool in the main hand, which can break. Nothing in creative mode. @since 1.2.0 */
    default void damageMainHand(int uses) {
    }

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

    /**
     * Completes an advancement, whatever it asks for. Only on the server.
     *
     * @return false if it already had it, or there is no such advancement
     * @since 1.2.0
     */
    default boolean award(String advancement) {
        return false;
    }

    /** The player as an entity: position, health, world. */
    EntityRef entity();

    /** Gives a stack; what does not fit is dropped at the player's feet. */
    void give(ItemRef stack);

    /** The native player object. */
    Object raw();
}