package totelumarpinades.registries.api;

/**
 * The body of a creature made with {@link CreatureSpec}, the same in every version.
 *
 * @since 1.2.0
 */
public interface CreatureRef extends EntityRef {
    /** Numbers that the server sets and the clients read, for example what it is doing. */
    int SLOTS = 12;

    int slot(int n);

    void slot(int n, int value);

    /** Ticks since it appeared or loaded. */
    int ticks();

    boolean onGround();

    boolean inWater();

    /** Something stopped it in the last tick. */
    boolean blocked();

    double motionX();

    double motionY();

    double motionZ();

    /**
     * Moves by its own strength during this tick. Call it every tick: without orders it stops.
     *
     * @param heading direction in degrees, as in {@link #yaw()}
     * @param speed   blocks per second
     * @param climb   vertical speed in blocks per second, for creatures that swim or fly, and for a {@link #ghost(boolean) ghost}.
     *                Out of the water, a swimmer that is given one other than 0 does not fall: it is up to its mind how it leaps.
     *                With 0, those that fly let themselves fall
     */
    void drive(float heading, double speed, double climb);

    /**
     * A ghost has no weight and passes through blocks: {@link #drive} takes it exactly where it says, and it stays there without orders.
     * For one that holds on to a trunk, hangs from a branch, rides on another's back or goes into its burrow. Where it may go is up to its mind.
     * Blows still reach it, but nobody pushes it.
     * It is not saved: when it loads, the mind turns it on again.
     */
    default void ghost(boolean on) {
    }

    default boolean ghost() {
        return false;
    }

    /** Jumps high enough to clear this many blocks, with a little to spare. Only from the ground or the water. */
    void jump(double height);

    /** Adds speed from outside, in blocks per second. It fades with friction. */
    void push(double x, double y, double z);

    /** Turns the whole body. */
    void turn(float yaw);

    /** Where the head points, apart from the body. */
    void look(float yaw, float pitch);

    /**
     * Asks the pathfinder of the game. Costly: ask seldom.
     *
     * @param range how far to search, in blocks
     * @return x, y, z of each step, or null if there is no way. It may end before the place asked for.
     */
    double[] path(double x, double y, double z, float range);

    /** Nothing solid between its eyes and the other's body. */
    boolean canSee(EntityRef other);

    /** Hits with its own damage, multiplied. Returns false if the other one did not take any. */
    boolean strike(EntityRef other, float times);

    /** Grows or shrinks what can be hit, from the size in its spec. */
    void resize(float scale);

    float size();

    /** Everyone near hears it, and it follows the creature. The range grows with volumes over 1: 16 blocks each. */
    void sound(String id, float volume, float pitch);

    CreatureMind mind();
}
