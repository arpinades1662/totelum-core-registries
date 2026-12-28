//? if fabric {
package totelumarpinades.registries.impl;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
//? if >=1.19 {
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
//?} else {
/*import net.fabricmc.fabric.api.command.v1.CommandRegistrationCallback;
*///?}

public final class FabricEntry implements ModInitializer {
    @Override
    public void onInitialize() {
        Network.init();
        ServerLifecycleEvents.SERVER_STARTED.register(server -> Hooks.started());
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> Hooks.stopping());
        ServerTickEvents.END_SERVER_TICK.register(server -> Hooks.tick());
        ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> EntityHooks.joined(entity));
        PlayerBlockBreakEvents.BEFORE.register((level, player, pos, state, entity) -> Hooks.canBreak(level, player, pos, state));
        //? if >=1.19 {
        CommandRegistrationCallback.EVENT.register((dispatcher, context, side) -> ServerCommands.register(dispatcher));
        //?} else {
        /*CommandRegistrationCallback.EVENT.register((dispatcher, dedicated) -> ServerCommands.register(dispatcher));
        *///?}
    }
}
//?}