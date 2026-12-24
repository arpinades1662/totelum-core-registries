package totelumarpinades.registries.impl;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.world.entity.player.Player;
import totelumarpinades.registries.api.CommandSpec;
import totelumarpinades.registries.api.PlayerRef;

import java.util.List;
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
                    .requires(source -> allowed(source, spec.permission()))
                    .executes(c -> run(spec, c.getSource(), ""))
                    .then(Commands.argument("args", StringArgumentType.greedyString())
                            .executes(c -> run(spec, c.getSource(), StringArgumentType.getString(c, "args")))));
        }
    }

    private static boolean allowed(CommandSourceStack source, int level) {
        //? if >=1.21.11 {
        /*return level == 0 || source.permissions().hasPermission(new Permission.HasCommandLevel(PermissionLevel.byId(level)));
        *///?} else {
        return source.hasPermission(level);
        //?}
    }

    private static int run(CommandSpec spec, CommandSourceStack source, String args) {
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