package totelumarpinades.registries.impl;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.world.entity.player.Player;
import totelumarpinades.registries.api.CommandSpec;
import totelumarpinades.registries.api.PlayerRef;
import totelumarpinades.registries.api.WorldRef;

import java.util.List;
//? if >=26.4 {
/*import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.PermissionProviderCheck;
*///?}
//? if >=1.21.11 {
/*import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionLevel;
*///?}

final class ServerCommands {
    private ServerCommands() {
    }

    static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        for (CommandSpec spec : CommandSpec.all()) {
            dispatcher.register(Commands.literal(spec.name())
                    //? if >=26.4 {
                    /*.requires(allowed(spec.permission()))
                    *///?} else {
                    .requires(source -> allowed(source, spec.permission()))
                    //?}
                    .executes(c -> run(spec, c.getSource(), ""))
                    //? if >=26.4 {
                    /*.then(Commands.argument("args", StringArgument.greedyString())
                    *///?} else {
                    .then(Commands.argument("args", StringArgumentType.greedyString())
                    //?}
                            .executes(c -> run(spec, c.getSource(), StringArgumentType.getString(c, "args")))));
        }
    }

    //? if >=26.4 {
    /*// From 26.4 the game rebuilds the command tree and only accepts its own permission checks and argument types.
    private static PermissionProviderCheck<CommandSourceStack> allowed(int level) {
        return new PermissionProviderCheck<>(level == 0 ? PermissionCheck.AlwaysPass.INSTANCE
                : new PermissionCheck.Require(new Permission.HasCommandLevel(PermissionLevel.byId(level))));
    }
    *///?} else {
    private static boolean allowed(CommandSourceStack source, int level) {
        //? if >=1.21.11 {
        /*return level == 0 || source.permissions().hasPermission(new Permission.HasCommandLevel(PermissionLevel.byId(level)));
        *///?} else {
        return source.hasPermission(level);
        //?}
    }
    //?}

    private static int run(CommandSpec spec, CommandSourceStack source, String args) {
        //? if >=1.14 && <1.16 {
        /*// In these versions what comes by RCON runs outside the thread of the world, where chests do not exist and chunks do not load.
        if (!source.getServer().isSameThread()) return java.util.concurrent.CompletableFuture.supplyAsync(() -> run(spec, source, args), source.getServer()).join();
        *///?}
        boolean[] failed = {false};
        spec.action().run(new CommandSpec.Call() {
            @Override
            public String sender() {
                return source.getTextName();
            }

            @Override
            public PlayerRef player() {
                return source.getEntity() instanceof Player ? new PlayerImpl((Player) source.getEntity()) : null;
            }

            @Override
            public WorldRef world() {
                return new WorldImpl(source.getLevel());
            }

            @Override
            public List<String> args() {
                return CommandSpec.split(args);
            }

            @Override
            public void reply(String text) {
                //? if >=1.20 {
                source.sendSuccess(() -> Texts.plain(text), false);
                //?} else {
                /*source.sendSuccess(Texts.plain(text), false);
                *///?}
            }

            @Override
            public void fail(String text) {
                failed[0] = true;
                source.sendFailure(Texts.plain(text));
            }
        });
        return failed[0] ? 0 : 1;
    }
}