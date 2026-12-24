package totelumarpinades.registries.impl;

import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;
import totelumarpinades.registries.api.Channel;
import totelumarpinades.registries.api.Totelum;

public final class Network {
    static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel(Totelum.ID);

    private Network() {
    }

    static void init() {
        CHANNEL.registerMessage(ToServer.class, Message.class, 0, Side.SERVER);
        CHANNEL.registerMessage(ToClient.class, Message.class, 1, Side.CLIENT);
    }

    /** Forge needs a public class with an empty constructor. */
    public static final class Message implements IMessage {
        byte[] data;

        public Message() {
        }

        Message(byte[] data) {
            this.data = data;
        }

        @Override
        public void fromBytes(ByteBuf buf) {
            data = new byte[buf.readableBytes()];
            buf.readBytes(data);
        }

        @Override
        public void toBytes(ByteBuf buf) {
            buf.writeBytes(data);
        }
    }

    public static final class ToServer implements IMessageHandler<Message, IMessage> {
        @Override
        public IMessage onMessage(Message m, MessageContext context) {
            FMLCommonHandler.instance().getWorldThread(context.netHandler).addScheduledTask(
                    () -> Channel.receiveOnServer(new PlayerImpl(context.getServerHandler().player), m.data));
            return null;
        }
    }

    public static final class ToClient implements IMessageHandler<Message, IMessage> {
        @Override
        public IMessage onMessage(Message m, MessageContext context) {
            FMLCommonHandler.instance().getWorldThread(context.netHandler).addScheduledTask(
                    () -> Channel.receiveOnClient(m.data));
            return null;
        }
    }
}