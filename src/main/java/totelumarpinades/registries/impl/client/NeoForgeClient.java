//? if neoforge {
/*package totelumarpinades.registries.impl.client;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;
//? if >=26.4 {
/^import net.neoforged.neoforge.client.event.RenderHudEvent;
^///?} else {
import net.neoforged.neoforge.client.event.RenderGuiEvent;
//?}
//? if >=1.20.5 {
/^import net.neoforged.neoforge.client.event.ClientTickEvent;
^///?} else {
import net.neoforged.neoforge.event.TickEvent;
//?}

// Only touched on a physical client.
public final class NeoForgeClient {
    private NeoForgeClient() {
    }

    public static void init(IEventBus mod) {
        mod.addListener((RegisterKeyMappingsEvent e) -> {
            //? if >=1.21.9 {
            /^Keys.categories(e::registerCategory);
            ^///?}
            Keys.flush(e::register);
        });
        IEventBus game = NeoForge.EVENT_BUS;
        //? if >=1.20.5 {
        /^game.addListener((ClientTickEvent.Post e) -> ClientHooks.tick());
        ^///?} else {
        game.addListener((TickEvent.ClientTickEvent e) -> {
            if (e.phase == TickEvent.Phase.END) ClientHooks.tick();
        });
        //?}
        //? if >=26.4 {
        /^game.addListener((RenderHudEvent.Post e) -> ClientHooks.hud(new CanvasImpl(e.getGuiGraphics())));
        ^///?} else {
        game.addListener((RenderGuiEvent.Post e) -> ClientHooks.hud(new CanvasImpl(e.getGuiGraphics())));
        //?}
    }
}
*///?}