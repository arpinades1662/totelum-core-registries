package totelumarpinades.registries.api;

/** Game events, always on the logical server and its thread. */
public final class Events {
    @FunctionalInterface
    public interface PlayerListener {
        void accept(PlayerRef player);
    }

    @FunctionalInterface
    public interface BlockBreak {
        /** Returns false to stop the player from breaking the block. */
        boolean allow(PlayerRef player, BlockRef block);
    }

    @FunctionalInterface
    public interface BlockPlace {
        void accept(PlayerRef player, BlockRef block);
    }

    @FunctionalInterface
    public interface WorldListener {
        void accept(WorldRef world);
    }

    /** The world is loaded and players can join. */
    public static final Event<Runnable> SERVER_STARTED = new Event<>();
    public static final Event<Runnable> SERVER_STOPPING = new Event<>();
    /** End of every server tick, 20 times per second. */
    public static final Event<Runnable> SERVER_TICK = new Event<>();
    /** After {@link #SERVER_TICK}, once per dimension. It starts when the first player joins. @since 1.2.0 */
    public static final Event<WorldListener> WORLD_TICK = new Event<>();
    public static final Event<PlayerListener> PLAYER_JOIN = new Event<>();
    public static final Event<PlayerListener> PLAYER_LEAVE = new Event<>();
    public static final Event<BlockBreak> BLOCK_BREAK = new Event<>();
    /** A player is placing a block, just before it appears. @since 1.1.0 */
    public static final Event<BlockPlace> BLOCK_PLACE = new Event<>();

    private Events() {
    }
}