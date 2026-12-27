package totelumarpinades.registries.impl;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;
import totelumarpinades.registries.api.Channel;
import totelumarpinades.registries.api.Totelum;
import totelumarpinades.registries.impl.client.Following;

public final class Network {
    static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel(Totelum.ID);

    private Network() {
    }

    static void init() {
        CHANNEL.registerMessage(ToServer.class, Message.class, 0, Side.SERVER);
        CHANNEL.registerMessage(ToClient.class, Message.class, 1, Side.CLIENT);
        CHANNEL.registerMessage(Hears.class, Voice.class, 2, Side.CLIENT);
    }

    /** Everyone near hears a sound that goes with the one who makes it. In 1.12.2 the game can only leave them at a place. */
    static void follow(Entity who, String id, float volume, float pitch) {
        SoundEvent sound = OldNames.sound(id);
        if (sound == null || who.world.isRemote) return;
        Voice v = new Voice();
        v.who = who.getEntityId();
        v.sound = SoundEvent.REGISTRY.getIDForObject(sound);
        v.x = (float) who.posX;
        v.y = (float) who.posY;
        v.z = (float) who.posZ;
        v.volume = volume;
        v.pitch = pitch;
        CHANNEL.sendToAllAround(v, new NetworkRegistry.TargetPoint(who.dimension, who.posX, who.posY, who.posZ, 16 * Math.max(1, volume)));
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

    public static final class Voice implements IMessage {
        int who;
        int sound;
        float x;
        float y;
        float z;
        float volume;
        float pitch;

        @Override
        public void fromBytes(ByteBuf buf) {
            who = buf.readInt();
            sound = buf.readInt();
            x = buf.readFloat();
            y = buf.readFloat();
            z = buf.readFloat();
            volume = buf.readFloat();
            pitch = buf.readFloat();
        }

        @Override
        public void toBytes(ByteBuf buf) {
            buf.writeInt(who).writeInt(sound).writeFloat(x).writeFloat(y).writeFloat(z).writeFloat(volume).writeFloat(pitch);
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

    public static final class Hears implements IMessageHandler<Voice, IMessage> {
        @Override
        public IMessage onMessage(Voice v, MessageContext context) {
            SoundEvent sound = SoundEvent.REGISTRY.getObjectById(v.sound);
            if (sound != null) FMLCommonHandler.instance().getWorldThread(context.netHandler).addScheduledTask(
                    () -> Following.play(v.who, sound, v.x, v.y, v.z, v.volume, v.pitch));
            return null;
        }
    }
}
