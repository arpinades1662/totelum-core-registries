//? if forge {
/*package totelumarpinades.registries.impl;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
//? if >=1.16 {
import net.minecraftforge.event.RegisterCommandsEvent;
//?} else {
/^import net.minecraftforge.fml.event.server.FMLServerStartingEvent;
^///?}
import net.minecraftforge.event.TickEvent;
//? if >=1.16.5 {
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
//?} elif >=1.16 {
/^import net.minecraftforge.fml.DeferredWorkQueue;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
^///?}
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import totelumarpinades.registries.api.Totelum;
import totelumarpinades.registries.impl.client.ForgeClient;
//? if >=1.19 {
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.registries.RegisterEvent;
//?} else {
/^import net.minecraftforge.event.world.BlockEvent;
^///?}
//? if >=1.18 {
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
//?} elif >=1.17 {
/^import net.minecraftforge.fmlserverevents.FMLServerStartedEvent;
import net.minecraftforge.fmlserverevents.FMLServerStoppingEvent;
^///?} else {
/^import net.minecraftforge.fml.event.server.FMLServerStartedEvent;
import net.minecraftforge.fml.event.server.FMLServerStoppingEvent;
^///?}
//? if <1.21.6 {
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
//?}

@Mod(Totelum.ID)
public final class ForgeEntry {
    //? if >=1.21.6 {
    /^public ForgeEntry(FMLJavaModLoadingContext context) {
        Network.init();
        RegisterEvent.getBus(context.getModBusGroup()).addListener(Registrar::onRegister);
        //? if >=1.21.9 {
        /^¹EntityAttributeCreationEvent.BUS.addListener(e -> ModCreature.attributes(e::put));
        ¹^///?} else {
        EntityAttributeCreationEvent.getBus(context.getModBusGroup()).addListener(e -> ModCreature.attributes(e::put));
        //?}
        if (Totelum.platform().isClient()) ForgeClient.init(context.getModBusGroup());
        ServerStartedEvent.BUS.addListener(e -> Hooks.started());
        ServerStoppingEvent.BUS.addListener(e -> Hooks.stopping());
        TickEvent.ServerTickEvent.Post.BUS.addListener(e -> Hooks.tick());
        net.minecraftforge.event.entity.EntityJoinLevelEvent.BUS.addListener((net.minecraftforge.event.entity.EntityJoinLevelEvent e) -> EntityHooks.joined(e.getEntity()));
        PlayerEvent.PlayerLoggedInEvent.BUS.addListener(e -> Hooks.join((Player) e.getEntity()));
        PlayerEvent.PlayerLoggedOutEvent.BUS.addListener(e -> Hooks.leave((Player) e.getEntity()));
        RegisterCommandsEvent.BUS.addListener(e -> ServerCommands.register(e.getDispatcher()));
        // Returning true cancels the event.
        BlockEvent.BreakEvent.BUS.addListener(e -> !Hooks.canBreak((Level) e.getLevel(), e.getPlayer(), e.getPos(), e.getState()));
    }
    ^///?} else {
    public ForgeEntry() {
        Network.init();
        // The list of servers does not cross out those with another version of this library, or without it. Later, mods.toml says it.
        //? if >=1.17 && <1.18.2 {
        /^net.minecraftforge.fml.ModLoadingContext.get().registerExtensionPoint(net.minecraftforge.fml.IExtensionPoint.DisplayTest.class,
                () -> new net.minecraftforge.fml.IExtensionPoint.DisplayTest(() -> "", (version, network) -> true));
        ^///?}
        //? if <1.17 {
        /^net.minecraftforge.fml.ModLoadingContext.get().registerExtensionPoint(net.minecraftforge.fml.ExtensionPoint.DISPLAYTEST,
                () -> org.apache.commons.lang3.tuple.Pair.of(() -> "", (version, network) -> true));
        ^///?}
        IEventBus mod = FMLJavaModLoadingContext.get().getModEventBus();
        //? if >=1.19 {
        mod.addListener(Registrar::onRegister);
        //?} else {
        /^mod.register(new Registrar.Listener());
        ^///?}
        //? if >=1.16.5 {
        mod.addListener((EntityAttributeCreationEvent e) -> ModCreature.attributes(e::put));
        //?} elif >=1.16 {
        /^mod.addListener((FMLCommonSetupEvent e) -> DeferredWorkQueue.runLater(() -> ModCreature.attributes(net.minecraft.world.entity.ai.attributes.DefaultAttributes::put)));
        ^///?}
        //? if >=1.19.3 && <1.20 {
        /^mod.addListener(Tabs::onTabs);
        ^///?}
        if (Totelum.platform().isClient()) ForgeClient.init(mod);
        IEventBus game = MinecraftForge.EVENT_BUS;
        //? if >=1.18 {
        game.addListener((ServerStartedEvent e) -> Hooks.started());
        game.addListener((ServerStoppingEvent e) -> Hooks.stopping());
        //?} else {
        /^game.addListener((FMLServerStartedEvent e) -> Hooks.started());
        game.addListener((FMLServerStoppingEvent e) -> Hooks.stopping());
        ^///?}
        game.addListener((TickEvent.ServerTickEvent e) -> {
            if (e.phase == TickEvent.Phase.END) Hooks.tick();
        });
        //? if >=1.19 {
        game.addListener((net.minecraftforge.event.entity.EntityJoinLevelEvent e) -> EntityHooks.joined(e.getEntity()));
        //?} else {
        /^game.addListener((net.minecraftforge.event.entity.EntityJoinWorldEvent e) -> EntityHooks.joined(e.getEntity()));
        ^///?}
        game.addListener((PlayerEvent.PlayerLoggedInEvent e) -> Hooks.join((Player) e.getEntity()));
        game.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> Hooks.leave((Player) e.getEntity()));
        //? if >=1.16 {
        game.addListener((RegisterCommandsEvent e) -> ServerCommands.register(e.getDispatcher()));
        //?} else {
        /^game.addListener((FMLServerStartingEvent e) -> ServerCommands.register(e.getCommandDispatcher()));
        ^///?}
        game.addListener((BlockEvent.BreakEvent e) -> {
            //? if >=1.19 {
            Level level = (Level) e.getLevel();
            //?} else {
            /^Level level = (Level) e.getWorld();
            ^///?}
            if (!Hooks.canBreak(level, e.getPlayer(), e.getPos(), e.getState())) e.setCanceled(true);
        });
    }
    //?}
}
*///?}