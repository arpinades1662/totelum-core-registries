//? if <1.11 {
package totelumarpinades.registries.old;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
/*? if >=1.8 {*/import net.minecraft.network.play.server.SPacketChat;/*?}*/
import net.minecraft.util.text.ITextComponent;

public final class OnEntityPlayer {
    private OnEntityPlayer() {
    }

    // The server can write over the hotbar; the client on its own, only in the chat.
    public static void sendStatusMessage(EntityPlayer who, ITextComponent text, boolean overHotbar) {
        //? if >=1.8 {
        if (overHotbar && who instanceof EntityPlayerMP) ((EntityPlayerMP) who).connection.sendPacket(new SPacketChat(text, (byte) 2));
        //?} else {
        // The game does not send those: the library does it.
        if (overHotbar && who instanceof EntityPlayerMP) totelumarpinades.registries.impl.Network.hint((EntityPlayerMP) who, text);
        //?}
        else who.sendMessage(text);
    }

    //? if <1.8 {
    public static boolean isSpectator(EntityPlayer who) {
        return false;
    }
    //?}
}
//?}
