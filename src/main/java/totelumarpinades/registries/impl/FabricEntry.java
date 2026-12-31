//? if fabric {
package totelumarpinades.registries.impl;

import net.fabricmc.api.ModInitializer;
//? if (>=1.14.4 && <1.15) || (>=1.15.2 && <1.16) || >=1.16.1 {
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
//?} else {
/*import net.fabricmc.fabric.api.event.server.ServerStartCallback;
import net.fabricmc.fabric.api.event.server.ServerStopCallback;
import net.fabricmc.fabric.api.event.server.ServerTickCallback;
*///?}
//? if (>=1.14.4 && <1.15) || (>=1.15.2 && <1.16) || >=1.16.2 {
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
//?}
//? if >=1.19 {
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
//?} elif (>=1.14.4 && <1.15) || (>=1.15.2 && <1.16) || >=1.16 {
/*import net.fabricmc.fabric.api.command.v1.CommandRegistrationCallback;
*///?} else {
/*import net.fabricmc.fabric.api.registry.CommandRegistry;
*///?}

public final class FabricEntry implements ModInitializer {
    @Override
    public void onInitialize() {
        Network.init();
        //? if <1.14.4 || (>=1.15 && <1.15.2) || (>=1.16 && <1.16.1) {
        /*// The Fabric API that each of these versions got. The rest is in JoinMixin and BreakMixin.
        ServerStartCallback.EVENT.register(server -> Hooks.started());
        ServerStopCallback.EVENT.register(server -> Hooks.stopping());
        ServerTickCallback.EVENT.register(server -> Hooks.tick());
        *///?} else {
        ServerLifecycleEvents.SERVER_STARTED.register(server -> Hooks.started());
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> Hooks.stopping());
        ServerTickEvents.END_SERVER_TICK.register(server -> Hooks.tick());
        ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> EntityHooks.joined(entity));
        //?}
        // Not all of them have it: there, BreakMixin.
        //? if (>=1.14.4 && <1.15) || (>=1.15.2 && <1.16) || >=1.16.2
        PlayerBlockBreakEvents.BEFORE.register((level, player, pos, state, entity) -> Hooks.canBreak(level, player, pos, state));
        //? if >=1.19 {
        CommandRegistrationCallback.EVENT.register((dispatcher, context, side) -> ServerCommands.register(dispatcher));
        //?} elif (>=1.14.4 && <1.15) || (>=1.15.2 && <1.16) || >=1.16 {
        /*CommandRegistrationCallback.EVENT.register((dispatcher, dedicated) -> ServerCommands.register(dispatcher));
        *///?} else {
        /*CommandRegistry.INSTANCE.register(false, ServerCommands::register);
        *///?}
    }
}
//?}