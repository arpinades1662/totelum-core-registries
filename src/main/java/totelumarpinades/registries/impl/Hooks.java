package totelumarpinades.registries.impl;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import totelumarpinades.registries.api.Events;
import totelumarpinades.registries.api.Totelum;

/** Where the events of every loader meet. */
public final class Hooks {
    private static MinecraftServer server;

    private Hooks() {
    }

    static void started() {
        for (String name : Registrar.forgotten()) {
            Totelum.mod(Totelum.ID).log().error("Never registered: {}. Is the registry id right, and was it done during mod loading?", name);
        }
        Events.SERVER_STARTED.fire(Runnable::run);
    }

    static void stopping() {
        Events.SERVER_STOPPING.fire(Runnable::run);
        server = null;
        EntityHooks.forget();
    }

    static void tick() {
        EntityHooks.appeared();
        Events.SERVER_TICK.fire(Runnable::run);
        if (server == null) return;
        for (ServerLevel l : server.getAllLevels()) Events.WORLD_TICK.fire(x -> x.accept(new WorldImpl(l)));
    }

    public static void join(Player player) {
        if (WorldImpl.of(player) instanceof ServerLevel) server = ((ServerLevel) WorldImpl.of(player)).getServer();
        Events.PLAYER_JOIN.fire(l -> l.accept(new PlayerImpl(player)));
    }

    public static void leave(Player player) {
        Events.PLAYER_LEAVE.fire(l -> l.accept(new PlayerImpl(player)));
    }

    public static boolean canBreak(Level level, Player player, BlockPos pos, BlockState state) {
        if (level.isClientSide()) return true;
        return Events.BLOCK_BREAK.allows(l -> l.allow(new PlayerImpl(player), Refs.block(level, pos, state)));
    }
}