//? if fabric {
package totelumarpinades.registries.impl.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
//? if >=26.4 {
/*import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
*///?} elif >=1.17 {
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
//?} else {
/*import net.fabricmc.fabric.api.client.rendereregistry.v1.EntityRendererRegistry;
*///?}
//? if >=1.21.6 {
/*import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import totelumarpinades.registries.api.Totelum;
import totelumarpinades.registries.impl.Ids;
*///?} else {
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
//?}

public final class FabricClient {
    private FabricClient() {
    }

    public static void init() {
        //? if >=26.4 {
        /*Creatures.register((type, drawer) -> Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, BuiltInRegistries.ENTITY_TYPE.getKey(type), drawer));
        *///?} elif >=1.17 {
        Creatures.register(EntityRendererRegistry::register);
        //?} else {
        /*Creatures.register((type, drawer) -> EntityRendererRegistry.INSTANCE.register(type, (all, context) -> drawer.apply(all)));
        *///?}
        ClientTickEvents.END_CLIENT_TICK.register(client -> ClientHooks.tick());
        //? if >=26.4 {
        /*HudElementRegistry.addLast(Ids.of(Totelum.ID + ":hud"), g -> ClientHooks.hud(new CanvasImpl(g)));
        *///?} elif >=1.21.6 {
        /*HudElementRegistry.addLast(Ids.of(Totelum.ID + ":hud"), (g, delta) -> ClientHooks.hud(new CanvasImpl(g)));
        *///?} else {
        HudRenderCallback.EVENT.register((g, delta) -> ClientHooks.hud(new CanvasImpl(g)));
        //?}
    }
}
//?}