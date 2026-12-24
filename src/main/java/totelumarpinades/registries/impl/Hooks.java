package totelumarpinades.registries.impl;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import totelumarpinades.registries.api.Events;
import totelumarpinades.registries.api.Totelum;

/** Where the events of every loader meet. */
final class Hooks {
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
    }

    static void tick() {
        Events.SERVER_TICK.fire(Runnable::run);
    }

    static void join(Player player) {
        Events.PLAYER_JOIN.fire(l -> l.accept(new PlayerImpl(player)));
    }

    static void leave(Player player) {
        Events.PLAYER_LEAVE.fire(l -> l.accept(new PlayerImpl(player)));
    }

    static boolean canBreak(Level level, Player player, BlockPos pos, BlockState state) {
        if (level.isClientSide()) return true;
        return Events.BLOCK_BREAK.allows(l -> l.allow(new PlayerImpl(player), Refs.block(level, pos, state)));
    }
}