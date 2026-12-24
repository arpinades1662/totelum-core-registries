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

    /** The world is loaded and players can join. */
    public static final Event<Runnable> SERVER_STARTED = new Event<>();
    public static final Event<Runnable> SERVER_STOPPING = new Event<>();
    /** End of every server tick, 20 times per second. */
    public static final Event<Runnable> SERVER_TICK = new Event<>();
    public static final Event<PlayerListener> PLAYER_JOIN = new Event<>();
    public static final Event<PlayerListener> PLAYER_LEAVE = new Event<>();
    public static final Event<BlockBreak> BLOCK_BREAK = new Event<>();

    private Events() {
    }
}