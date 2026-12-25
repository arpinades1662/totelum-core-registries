//? if forge {
/*package totelumarpinades.registries.impl.client;

import net.minecraftforge.event.TickEvent;
//? if >=1.19 {
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
//?}
//? if >=1.20.6 {
/^import net.minecraftforge.client.event.AddGuiOverlayLayersEvent;
import totelumarpinades.registries.api.Totelum;
import totelumarpinades.registries.impl.Ids;
^///?} elif >=1.19 {
import net.minecraftforge.client.event.RenderGuiEvent;
//?} else {
/^import net.minecraftforge.client.event.RenderGameOverlayEvent;
^///?}
//? if >=1.21.6 {
/^import net.minecraftforge.eventbus.api.bus.BusGroup;
^///?} else {
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
//?}
//? if >=1.18 && <1.19 {
/^import net.minecraftforge.client.ClientRegistry;
^///?} elif >=1.17 && <1.19 {
/^import net.minecraftforge.fmlclient.registry.ClientRegistry;
^///?} elif <1.17 {
/^import net.minecraftforge.fml.client.registry.ClientRegistry;
^///?}
//? if <1.19 {
/^import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
^///?}

// Only touched on a physical client.
public final class ForgeClient {
    private ForgeClient() {
    }

    //? if >=1.21.6 {
    /^public static void init(BusGroup mod) {
        //? if >=1.21.11 {
        /^¹RegisterKeyMappingsEvent.BUS.addListener(e -> Keys.flush(e::register));
        AddGuiOverlayLayersEvent.BUS.addListener(ForgeClient::layers);
        ¹^///?} else {
        RegisterKeyMappingsEvent.getBus(mod).addListener(e -> Keys.flush(e::register));
        AddGuiOverlayLayersEvent.getBus(mod).addListener(ForgeClient::layers);
        //?}
        TickEvent.ClientTickEvent.Post.BUS.addListener(e -> ClientHooks.tick());
    }
    ^///?} else {
    public static void init(IEventBus mod) {
        //? if >=1.19 {
        mod.addListener((RegisterKeyMappingsEvent e) -> Keys.flush(e::register));
        //?} else {
        /^mod.addListener((FMLClientSetupEvent e) -> e.enqueueWork(() -> Keys.flush(ClientRegistry::registerKeyBinding)));
        ^///?}
        //? if >=1.20.6 {
        /^mod.addListener(ForgeClient::layers);
        ^///?}
        IEventBus game = MinecraftForge.EVENT_BUS;
        game.addListener((TickEvent.ClientTickEvent e) -> {
            if (e.phase == TickEvent.Phase.END) ClientHooks.tick();
        });
        //? if >=1.20 && <1.20.6 {
        game.addListener((RenderGuiEvent.Post e) -> ClientHooks.hud(new CanvasImpl(e.getGuiGraphics())));
        //?} elif >=1.19 && <1.20 {
        /^game.addListener((RenderGuiEvent.Post e) -> ClientHooks.hud(new CanvasImpl(e.getPoseStack())));
        ^///?} elif <1.19 {
        /^game.addListener((RenderGameOverlayEvent.Post e) -> {
            if (e.getType() == RenderGameOverlayEvent.ElementType.ALL) ClientHooks.hud(new CanvasImpl(e.getMatrixStack()));
        });
        ^///?}
    }
    //?}

    //? if >=1.20.6 {
    /^private static void layers(AddGuiOverlayLayersEvent e) {
        e.getLayeredDraw().add(Ids.of(Totelum.ID + ":hud"), (g, delta) -> ClientHooks.hud(new CanvasImpl(g)));
    }
    ^///?}
}
*///?}