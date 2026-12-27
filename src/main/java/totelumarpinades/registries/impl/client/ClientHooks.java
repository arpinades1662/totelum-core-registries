package totelumarpinades.registries.impl.client;

import net.minecraft.client.Minecraft;
import totelumarpinades.registries.api.client.Client;

/** Where the client events of every loader meet. */
public final class ClientHooks {
    private static volatile boolean reloaded;

    private ClientHooks() {
    }

    /** From any thread; the listeners run in the next tick. */
    public static void reloaded() {
        reloaded = true;
    }

    static void tick() {
        if (reloaded) {
            reloaded = false;
            SmoothTexture.forget();
            Client.RESOURCES_RELOADED.fire(Runnable::run);
        }
        SmoothTexture.tidy();
        Puffs.tick();
        Client.TICK.fire(Runnable::run);
        HeldHooks.steady();
    }

    static void hud(CanvasImpl canvas) {
        if (hidden() || Minecraft.getInstance().player == null) return;
        float partial = partialTick();
        Client.HUD.fire(h -> h.draw(canvas, partial));
    }

    private static boolean hidden() {
        //? if >=26.2 {
        /*return Minecraft.getInstance().gui.hud.isHidden();
        *///?} else {
        return Minecraft.getInstance().options.hideGui;
        //?}
    }

    static float partialTick() {
        //? if >=1.21.2 {
        /*return Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
        *///?} elif >=1.21 {
        /*return Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
        *///?} else {
        return Minecraft.getInstance().getFrameTime();
        //?}
    }
}