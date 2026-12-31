//? if forge {
/*package totelumarpinades.registries.impl.client;

import net.minecraftforge.event.TickEvent;
//? if >=26.4 {
/^import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraftforge.registries.RegisterEvent;
^///?} elif >=1.17 {
import net.minecraftforge.client.event.EntityRenderersEvent;
//?} else {
/^import net.minecraftforge.fml.client.registry.RenderingRegistry;
^///?}
//? if >=1.19 {
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
//?}
//? if >=1.21.8 || (>=1.21.1 && <1.21.6) || (>=1.20.6 && <1.21) {
/^import net.minecraftforge.client.event.AddGuiOverlayLayersEvent;
import totelumarpinades.registries.api.Totelum;
import totelumarpinades.registries.impl.Ids;
^///?} elif >=1.21 {
/^// This Forge has no event for it: HudMixin.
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
//? if <1.16.2 {
/^import net.minecraftforge.fml.DeferredWorkQueue;
^///?}

// Only touched on a physical client.
public final class ForgeClient {
    private ForgeClient() {
    }

    //? if >=1.21.6 {
    /^public static void init(BusGroup mod) {
        //? if >=26.4 {
        /^¹RegisterEvent.getBus(mod).addListener(e -> e.register(ClientRegistries.ENTITY_RENDERER, to -> Creatures.register((type, drawer) -> to.register(BuiltInRegistries.ENTITY_TYPE.getKey(type), drawer))));
        ¹^///?} elif >=1.21.9 {
        /^¹EntityRenderersEvent.RegisterRenderers.BUS.addListener(e -> Creatures.register(e::registerEntityRenderer));
        ¹^///?} else {
        EntityRenderersEvent.RegisterRenderers.getBus(mod).addListener(e -> Creatures.register(e::registerEntityRenderer));
        //?}
        //? if >=1.21.11 {
        /^¹RegisterKeyMappingsEvent.BUS.addListener(e -> Keys.flush(e::register));
        AddGuiOverlayLayersEvent.BUS.addListener(ForgeClient::layers);
        ¹^///?} else {
        RegisterKeyMappingsEvent.getBus(mod).addListener(e -> Keys.flush(e::register));
        //?}
        //? if >=1.21.8 && <1.21.11 {
        /^¹AddGuiOverlayLayersEvent.getBus(mod).addListener(ForgeClient::layers);
        ¹^///?}
        TickEvent.ClientTickEvent.Post.BUS.addListener(e -> ClientHooks.tick());
    }
    ^///?} else {
    public static void init(IEventBus mod) {
        //? if >=1.19 {
        mod.addListener((RegisterKeyMappingsEvent e) -> Keys.flush(e::register));
        //?} elif >=1.16.2 {
        /^mod.addListener((FMLClientSetupEvent e) -> e.enqueueWork(() -> Keys.flush(ClientRegistry::registerKeyBinding)));
        ^///?} else {
        /^mod.addListener((FMLClientSetupEvent e) -> DeferredWorkQueue.runLater(() -> Keys.flush(ClientRegistry::registerKeyBinding)));
        ^///?}
        //? if >=1.17 {
        mod.addListener((EntityRenderersEvent.RegisterRenderers e) -> Creatures.register(e::registerEntityRenderer));
        //?} elif <1.15 {
        /^mod.addListener((FMLClientSetupEvent e) -> Creatures.register(drawer -> RenderingRegistry.registerEntityRenderingHandler(totelumarpinades.registries.impl.ModCreature.class, drawer::apply)));
        ^///?} else {
        /^mod.addListener((FMLClientSetupEvent e) -> Creatures.register((type, drawer) -> RenderingRegistry.registerEntityRenderingHandler(type, drawer::apply)));
        ^///?}
        //? if >=1.21.1 || (>=1.20.6 && <1.21) {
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
            if (e.getType() != RenderGameOverlayEvent.ElementType.ALL) return;
            //? if >=1.16 {
            ClientHooks.hud(new CanvasImpl(e.getMatrixStack()));
            //?} else {
            /^¹ClientHooks.hud();
            ¹^///?}
        });
        ^///?}
        //? if <1.15 {
        /^// After the water, before the hand.
        game.addListener((net.minecraftforge.client.event.RenderWorldLastEvent e) -> Puffs.draw(e.getPartialTicks()));
        ^///?}
    }
    //?}

    //? if >=1.21.8 || (>=1.21.1 && <1.21.6) || (>=1.20.6 && <1.21) {
    /^private static void layers(AddGuiOverlayLayersEvent e) {
        e.getLayeredDraw().add(Ids.of(Totelum.ID + ":hud"), (g, delta) -> ClientHooks.hud(new CanvasImpl(g)));
    }
    ^///?}
}
*///?}