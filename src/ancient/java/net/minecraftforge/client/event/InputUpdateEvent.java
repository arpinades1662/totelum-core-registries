package net.minecraftforge.client.event;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MovementInput;
import net.minecraftforge.event.entity.player.PlayerEvent;

/** That of 1.12.2. {@link totelumarpinades.registries.impl.client.Strides} sends it. */
public class InputUpdateEvent extends PlayerEvent {
    private final MovementInput movementInput;

    public InputUpdateEvent(EntityPlayer player, MovementInput movementInput) {
        super(player);
        this.movementInput = movementInput;
    }

    public MovementInput getMovementInput() {
        return movementInput;
    }
}
