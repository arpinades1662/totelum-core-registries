//? if fabric {
package totelumarpinades.registries.impl.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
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