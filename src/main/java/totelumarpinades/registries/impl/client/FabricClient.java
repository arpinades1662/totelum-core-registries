//? if fabric {
package totelumarpinades.registries.impl.client;

//? if (>=1.14.4 && <1.15) || (>=1.15.2 && <1.16) || >=1.16.1 {
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
//?} else {
/*import net.fabricmc.fabric.api.event.client.ClientTickCallback;
*///?}
//? if >=26.4 {
/*import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
*///?} elif >=1.17.1 {
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
//?} elif >=1.15 {
/*import net.fabricmc.fabric.api.client.rendereregistry.v1.EntityRendererRegistry;
*///?} else {
/*import net.fabricmc.fabric.api.client.render.EntityRendererRegistry;
*///?}
//? if >=1.21.6 {
/*import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import totelumarpinades.registries.api.Totelum;
import totelumarpinades.registries.impl.Ids;
*///?} elif >=1.15.1 {
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
//?}

public final class FabricClient {
    private FabricClient() {
    }

    public static void init() {
        //? if >=26.4 {
        /*Creatures.register((type, drawer) -> Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, BuiltInRegistries.ENTITY_TYPE.getKey(type), drawer));
        *///?} elif >=1.17.1 {
        Creatures.register(EntityRendererRegistry::register);
        //?} elif >=1.17 {
        /*Creatures.register(EntityRendererRegistry.INSTANCE::register);
        *///?} elif <1.15 {
        /*Creatures.register(drawer -> EntityRendererRegistry.INSTANCE.register(totelumarpinades.registries.impl.ModCreature.class, (all, context) -> drawer.apply(all)));
        *///?} else {
        /*Creatures.register((type, drawer) -> EntityRendererRegistry.INSTANCE.register(type, (all, context) -> drawer.apply(all)));
        *///?}
        //? if (>=1.14.4 && <1.15) || (>=1.15.2 && <1.16) || >=1.16.1 {
        ClientTickEvents.END_CLIENT_TICK.register(client -> ClientHooks.tick());
        //?} else {
        /*ClientTickCallback.EVENT.register(client -> ClientHooks.tick());
        *///?}
        //? if >=26.4 {
        /*HudElementRegistry.addLast(Ids.of(Totelum.ID + ":hud"), g -> ClientHooks.hud(new CanvasImpl(g)));
        *///?} elif >=1.21.6 {
        /*HudElementRegistry.addLast(Ids.of(Totelum.ID + ":hud"), (g, delta) -> ClientHooks.hud(new CanvasImpl(g)));
        *///?} elif <1.15.1 {
        /*// The rest, in LateMixin and HudMixin: this API does not have them yet.
        *///?} elif <1.16 {
        /*HudRenderCallback.EVENT.register(delta -> ClientHooks.hud(new CanvasImpl()));
        *///?} else {
        HudRenderCallback.EVENT.register((g, delta) -> ClientHooks.hud(new CanvasImpl(g)));
        //?}
    }
}
//?}