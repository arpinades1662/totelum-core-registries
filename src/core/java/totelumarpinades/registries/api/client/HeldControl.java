package totelumarpinades.registries.api.client;

import totelumarpinades.registries.api.ItemRef;

/**
 * Items that use the mouse buttons their own way, such as guns. While one is in the main hand the game does not hit,
 * break blocks or use things, except the blocks of this library that do something, the hand does not bob when its data changes, and the player holds it with both hands.
 * Read the buttons with {@link Client#attackDown()} and {@link Client#useDown()}.
 *
 * @since 1.1.0
 */
public interface HeldControl {
    /** If the item is one of them. Also asked for the items of other players. */
    boolean handles(ItemRef stack);

    /** What the field of view is multiplied by, instead of what the game does when running or drawing a bow: 0.25 is a 4x sight. */
    default float zoom() {
        return 1;
    }

    /**
     * How much the view turns with the mouse: 1 is as usual. With a lot of zoom, less.
     *
     * @since 1.2.0
     */
    default float sensitivity() {
        return 1;
    }

    /**
     * The mouse wheel, before it changes the selected slot. Returns true to keep it.
     *
     * @param amount positive away from the player
     * @since 1.2.0
     */
    default boolean scroll(double amount) {
        return false;
    }

    /** Hides the crosshair of the game, to draw another one on the HUD. */
    default boolean hidesCrosshair() {
        return false;
    }

    /** What the player may do with the legs. */
    enum Movement {
        FREE, NO_SPRINT,
        /** Stops walking and running. Jumping and sneaking still work. */
        STILL
    }

    default Movement movement() {
        return Movement.FREE;
    }

    /** How much the view and the hand sway when walking: 1 is as usual, 0 is not at all. */
    default float bobbing() {
        return 1;
    }

    /**
     * How a right-handed player that holds it places the arms, seen from outside: x, y and z rotation of the right arm and
     * of the left one, in radians as in the player model, and from 0 to 1 how much they replace the usual ones, with both
     * arms pointing where the player looks. Null keeps the usual ones. Not used if {@link Client#posesArms()} is false.
     */
    default float[] arms(ItemRef stack) {
        return null;
    }
}