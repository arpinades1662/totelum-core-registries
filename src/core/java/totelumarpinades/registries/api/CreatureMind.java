package totelumarpinades.registries.api;

/**
 * The mind of one creature. It only exists on the server.
 *
 * @since 1.2.0
 */
public interface CreatureMind {
    /** 20 times per second while it is alive. Far from the players the game may stop it for a while without unloading it. */
    void tick();

    /** Before the armor counts. Returns the damage it should take; 0 or less cancels the hit. */
    default float hurt(EntityEvents.Hit hit, float amount) {
        return amount;
    }

    /** The killer is null if nobody did it. */
    default void died(EntityRef killer) {
    }

    /** Ticks the body stays in the world after dying. */
    default int lies() {
        return 20;
    }

    /** Right click with the main hand. Returns true if it did something. See also {@link CreatureSpec#takes}. */
    default boolean use(PlayerRef player) {
        return false;
    }

    /** The same on its body, while it {@link #lies}. */
    default boolean useBody(PlayerRef player) {
        return false;
    }

    /** Saved with the world. */
    default void save(ByteWriter out) {
    }

    /** With what {@link #save} wrote. Not called for a new creature. */
    default void load(ByteReader in) {
    }
}
