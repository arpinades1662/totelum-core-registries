//? if <1.8 {
package totelumarpinades.registries.old;

import net.minecraft.command.ICommandSender;
import net.minecraft.entity.Entity;

public final class OnICommandSender {
    private OnICommandSender() {
    }

    /** Null for the console and the blocks. */
    public static Entity getCommandSenderEntity(ICommandSender sender) {
        return sender instanceof Entity ? (Entity) sender : null;
    }
}
//?}
