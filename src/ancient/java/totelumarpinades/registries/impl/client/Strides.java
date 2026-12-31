package totelumarpinades.registries.impl.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.util.MovementInput;
import net.minecraftforge.client.event.InputUpdateEvent;
import net.minecraftforge.common.MinecraftForge;

/** Until 1.12.1 nobody tells when the game has read the keys to walk: this stands in front of whatever reads them. */
final class Strides extends MovementInput {
    private final EntityPlayerSP player;
    private final MovementInput keys;

    private Strides(EntityPlayerSP player, MovementInput keys) {
        this.player = player;
        this.keys = keys;
    }

    static void place() {
        EntityPlayerSP p = Minecraft.getMinecraft().player;
        if (p != null && p.movementInput != null && !(p.movementInput instanceof Strides)) p.movementInput = new Strides(p, p.movementInput);
    }

    @Override
    public void updatePlayerMoveState() {
        keys.updatePlayerMoveState();
        moveStrafe = keys.moveStrafe;
        moveForward = keys.moveForward;
        jump = keys.jump;
        sneak = keys.sneak;
        //? if >=1.9 {
        forwardKeyDown = keys.forwardKeyDown;
        backKeyDown = keys.backKeyDown;
        leftKeyDown = keys.leftKeyDown;
        rightKeyDown = keys.rightKeyDown;
        //?}
        MinecraftForge.EVENT_BUS.post(new InputUpdateEvent(player, this));
    }
}
