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

    //? if <1.16 {
    /*public static void hud() {
        hud(new CanvasImpl());
        //? if <1.15 {
        /^// What the game draws next expects it.
        com.mojang.blaze3d.platform.GlStateManager.color4f(1, 1, 1, 1);
        ^///?}
    }
    *///?}

    public static void hud(CanvasImpl canvas) {
        if (hidden() || Minecraft.getInstance().player == null) return;
        float partial = partialTick();
        Client.HUD.fire(h -> h.draw(canvas, partial));
    }

    /** From InventoryMixin. */
    public static void inventory(CanvasImpl canvas, int left, int top, int mouseX, int mouseY) {
        //? if >=1.17 {
        boolean free = Minecraft.getInstance().player.containerMenu.getCarried().isEmpty();
        //?} else {
        /*boolean free = Minecraft.getInstance().player.inventory.getCarried().isEmpty();
        *///?}
        Client.INVENTORY.fire(p -> p.draw(canvas, left, top, free ? mouseX : -10000, free ? mouseY : -10000));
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