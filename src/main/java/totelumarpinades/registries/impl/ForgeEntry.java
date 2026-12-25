//? if forge {
/*package totelumarpinades.registries.impl;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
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
        if (Totelum.platform().isClient()) ForgeClient.init(context.getModBusGroup());
        ServerStartedEvent.BUS.addListener(e -> Hooks.started());
        ServerStoppingEvent.BUS.addListener(e -> Hooks.stopping());
        TickEvent.ServerTickEvent.Post.BUS.addListener(e -> Hooks.tick());
        PlayerEvent.PlayerLoggedInEvent.BUS.addListener(e -> Hooks.join((Player) e.getEntity()));
        PlayerEvent.PlayerLoggedOutEvent.BUS.addListener(e -> Hooks.leave((Player) e.getEntity()));
        RegisterCommandsEvent.BUS.addListener(e -> ServerCommands.register(e.getDispatcher()));
        // Returning true cancels the event.
        BlockEvent.BreakEvent.BUS.addListener(e -> !Hooks.canBreak((Level) e.getLevel(), e.getPlayer(), e.getPos(), e.getState()));
    }
    ^///?} else {
    public ForgeEntry() {
        Network.init();
        IEventBus mod = FMLJavaModLoadingContext.get().getModEventBus();
        //? if >=1.19 {
        mod.addListener(Registrar::onRegister);
        //?} else {
        /^mod.register(new Registrar.Listener());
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
        game.addListener((PlayerEvent.PlayerLoggedInEvent e) -> Hooks.join((Player) e.getEntity()));
        game.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> Hooks.leave((Player) e.getEntity()));
        game.addListener((RegisterCommandsEvent e) -> ServerCommands.register(e.getDispatcher()));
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