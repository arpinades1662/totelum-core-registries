//? if neoforge {
/*package totelumarpinades.registries.impl;

import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import totelumarpinades.registries.api.Totelum;
import totelumarpinades.registries.impl.client.NeoForgeClient;
//? if >=26.1.2 {
/^import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
^///?} else {
import net.neoforged.neoforge.event.level.BlockEvent;
//?}
//? if >=1.20.5 {
/^import net.neoforged.neoforge.event.tick.ServerTickEvent;
^///?} else {
import net.neoforged.neoforge.event.TickEvent;
//?}

@Mod(Totelum.ID)
public final class NeoForgeEntry {
    public NeoForgeEntry(IEventBus mod) {
        mod.addListener(Registrar::onRegister);
        //? if >=1.20.4 {
        mod.addListener(Network::onPayloads);
        //?} else {
        /^Network.init();
        ^///?}
        mod.addListener((EntityAttributeCreationEvent e) -> ModCreature.attributes(e::put));
        if (Totelum.platform().isClient()) NeoForgeClient.init(mod);
        IEventBus game = NeoForge.EVENT_BUS;
        game.addListener((ServerStartedEvent e) -> Hooks.started());
        game.addListener((ServerStoppingEvent e) -> Hooks.stopping());
        //? if >=1.20.5 {
        /^game.addListener((ServerTickEvent.Post e) -> Hooks.tick());
        ^///?} else {
        game.addListener((TickEvent.ServerTickEvent e) -> {
            if (e.phase == TickEvent.Phase.END) Hooks.tick();
        });
        //?}
        game.addListener((net.neoforged.neoforge.event.entity.EntityJoinLevelEvent e) -> EntityHooks.joined(e.getEntity()));
        game.addListener((PlayerEvent.PlayerLoggedInEvent e) -> Hooks.join(e.getEntity()));
        game.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> Hooks.leave(e.getEntity()));
        game.addListener((RegisterCommandsEvent e) -> ServerCommands.register(e.getDispatcher()));
        //? if >=26.1.2 {
        /^game.addListener((BreakBlockEvent e) -> {
        ^///?} else {
        game.addListener((BlockEvent.BreakEvent e) -> {
        //?}
            if (!Hooks.canBreak((Level) e.getLevel(), e.getPlayer(), e.getPos(), e.getState())) e.setCanceled(true);
        });
    }
}
*///?}