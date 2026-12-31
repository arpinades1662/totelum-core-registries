package totelumarpinades.registries.impl;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import totelumarpinades.registries.api.Channel;
import totelumarpinades.registries.api.Totelum;

//? if fabric && ((>=1.14.4 && <1.15) || (>=1.15.2 && <1.16) || >=1.16.4) {
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
//?}
//? if fabric && (<1.14.4 || (>=1.15 && <1.15.2) || (>=1.16 && <1.16.4)) {
/*import io.netty.buffer.Unpooled;
import net.fabricmc.fabric.api.network.ClientSidePacketRegistry;
import net.fabricmc.fabric.api.network.ServerSidePacketRegistry;
*///?}
//? if fabric && <1.20.5 && ((>=1.14.4 && <1.15) || (>=1.15.2 && <1.16) || >=1.16.4) {
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
//?}
//? if fabric && >=1.20.5 {
/*import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
*///?}
//? if (fabric && >=1.20.5) || (neoforge && >=1.20.4) {
/*import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
*///?}
//? if (fabric || neoforge) && >=1.20.5 {
/*import net.minecraft.network.codec.StreamCodec;
*///?}
//? if neoforge {
/*import net.neoforged.neoforge.network.PacketDistributor;
*///?}
//? if neoforge && <1.20.4 {
/*import net.neoforged.neoforge.network.NetworkEvent;
import net.neoforged.neoforge.network.NetworkRegistry;
import net.neoforged.neoforge.network.simple.SimpleChannel;
*///?}
//? if neoforge && >=1.20.4 && <1.20.5 {
/*import net.neoforged.neoforge.network.event.RegisterPayloadHandlerEvent;
*///?}
//? if neoforge && >=1.20.5 {
/*import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
*///?}
//? if forge && <1.17 {
/*import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraftforge.fml.network.NetworkRegistry;
import net.minecraftforge.fml.network.PacketDistributor;
import net.minecraftforge.fml.network.simple.SimpleChannel;
*///?}
//? if forge && >=1.17 && <1.18 {
/*import net.minecraftforge.fmllegacy.network.NetworkEvent;
import net.minecraftforge.fmllegacy.network.NetworkRegistry;
import net.minecraftforge.fmllegacy.network.PacketDistributor;
import net.minecraftforge.fmllegacy.network.simple.SimpleChannel;
*///?}
//? if forge && >=1.18 && <1.20.2 {
/*import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
*///?}
//? if forge && >=1.20.2 {
/*import net.minecraftforge.event.network.CustomPayloadEvent;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;
*///?}
//? if forge && <1.20.2 {
/*import java.util.function.Supplier;
*///?}

/** One physical packet per direction; {@link Channel} shares it between all the mods. */
final class Network {
    static final ResourceLocation ID = Ids.of(Totelum.ID + ":main");

    private Network() {
    }

    private static byte[] read(FriendlyByteBuf buf) {
        byte[] data = new byte[buf.readableBytes()];
        buf.readBytes(data);
        return data;
    }

    /** Apart, so that a dedicated server never loads the client. */
    private static final class Here {
        /** Whether there is a server, and it would understand what is sent to it. */
        static boolean heard() {
            ClientPacketListener server = Minecraft.getInstance().getConnection();
            //? if neoforge && >=1.20.5 {
            /*return server != null && server.hasChannel(Payload.TYPE);
            *///?} else {
            return server != null;
            //?}
        }
    }

    //? if (fabric && >=1.20.5) || (neoforge && >=1.20.4) {
    /*static final class Payload implements CustomPacketPayload {
        //? if >=1.20.5 {
        /^static final Type<Payload> TYPE = new Type<>(ID);
        static final StreamCodec<FriendlyByteBuf, Payload> CODEC =
                StreamCodec.of((buf, p) -> buf.writeBytes(p.data), buf -> new Payload(read(buf)));
        ^///?}
        final byte[] data;

        Payload(byte[] data) {
            this.data = data;
        }

        //? if >=1.20.5 {
        /^@Override
        public Type<Payload> type() {
            return TYPE;
        }
        ^///?} else {
        @Override
        public void write(FriendlyByteBuf buf) {
            buf.writeBytes(data);
        }

        @Override
        public ResourceLocation id() {
            return ID;
        }
        //?}
    }
    *///?}

    // ------------------------------------------------------------------ Fabric
    //? if fabric && >=1.20.5 {
    /*static void init() {
        //? if >=26.1 {
        /^PayloadTypeRegistry.serverboundPlay().register(Payload.TYPE, Payload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(Payload.TYPE, Payload.CODEC);
        ^///?} else {
        PayloadTypeRegistry.playC2S().register(Payload.TYPE, Payload.CODEC);
        PayloadTypeRegistry.playS2C().register(Payload.TYPE, Payload.CODEC);
        //?}
        ServerPlayNetworking.registerGlobalReceiver(Payload.TYPE,
                (payload, context) -> Channel.receiveOnServer(new PlayerImpl(context.player()), payload.data));
    }

    static void initClient() {
        ClientPlayNetworking.registerGlobalReceiver(Payload.TYPE, (payload, context) -> Channel.receiveOnClient(payload.data));
    }

    static void toServer(byte[] data) {
        if (Here.heard()) ClientPlayNetworking.send(new Payload(data));
    }

    static void toPlayer(ServerPlayer player, byte[] data) {
        ServerPlayNetworking.send(player, new Payload(data));
    }
    *///?}
    // Up to 1.16.3, those that never got a later Fabric API have its first networking.
    //? if fabric && (<1.14.4 || (>=1.15 && <1.15.2) || (>=1.16 && <1.16.4)) {
    /*static void init() {
        ServerSidePacketRegistry.INSTANCE.register(ID, (context, buf) -> {
            byte[] data = read(buf);
            context.getTaskQueue().execute(() -> Channel.receiveOnServer(new PlayerImpl(context.getPlayer()), data));
        });
    }

    static void initClient() {
        ClientSidePacketRegistry.INSTANCE.register(ID, (context, buf) -> {
            byte[] data = read(buf);
            context.getTaskQueue().execute(() -> Channel.receiveOnClient(data));
        });
    }

    private static FriendlyByteBuf wrap(byte[] data) {
        return new FriendlyByteBuf(Unpooled.wrappedBuffer(data));
    }

    static void toServer(byte[] data) {
        if (Here.heard()) ClientSidePacketRegistry.INSTANCE.sendToServer(ID, wrap(data));
    }

    static void toPlayer(ServerPlayer player, byte[] data) {
        ServerSidePacketRegistry.INSTANCE.sendToPlayer(player, ID, wrap(data));
    }
    *///?}
    //? if fabric && <1.20.5 && ((>=1.14.4 && <1.15) || (>=1.15.2 && <1.16) || >=1.16.4) {
    static void init() {
        ServerPlayNetworking.registerGlobalReceiver(ID, (server, player, handler, buf, sender) -> {
            byte[] data = read(buf);
            server.execute(() -> Channel.receiveOnServer(new PlayerImpl(player), data));
        });
    }

    static void initClient() {
        ClientPlayNetworking.registerGlobalReceiver(ID, (client, handler, buf, sender) -> {
            byte[] data = read(buf);
            client.execute(() -> Channel.receiveOnClient(data));
        });
    }

    private static FriendlyByteBuf wrap(byte[] data) {
        FriendlyByteBuf buf = PacketByteBufs.create();
        buf.writeBytes(data);
        return buf;
    }

    static void toServer(byte[] data) {
        if (Here.heard()) ClientPlayNetworking.send(ID, wrap(data));
    }

    static void toPlayer(ServerPlayer player, byte[] data) {
        ServerPlayNetworking.send(player, ID, wrap(data));
    }
    //?}

    // ---------------------------------------------------------------- NeoForge
    //? if neoforge && >=1.20.5 {
    /*static void onPayloads(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");
        if (!Registrar.used()) registrar = registrar.optional();
        //? if >=1.21.7 {
        /^// With a single handler, these versions leave the client without one.
        registrar.playBidirectional(Payload.TYPE, Payload.CODEC, Network::handle, Network::handle);
        ^///?} else {
        registrar.playBidirectional(Payload.TYPE, Payload.CODEC, Network::handle);
        //?}
    }

    private static void handle(Payload payload, IPayloadContext context) {
        if (context.flow().isServerbound()) Channel.receiveOnServer(new PlayerImpl(context.player()), payload.data);
        else Channel.receiveOnClient(payload.data);
    }

    static void toServer(byte[] data) {
        if (!Here.heard()) return;
        //? if >=1.21.7 {
        /^net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(new Payload(data));
        ^///?} else {
        PacketDistributor.sendToServer(new Payload(data));
        //?}
    }

    static void toPlayer(ServerPlayer player, byte[] data) {
        // NeoForge throws if the client does not know the message. The fake players of other mods have no channel to ask.
        if (player.connection.getConnection().channel() == null || player.connection.hasChannel(Payload.TYPE)) PacketDistributor.sendToPlayer(player, new Payload(data));
    }
    *///?}
    //? if neoforge && >=1.20.4 && <1.20.5 {
    /*static void onPayloads(RegisterPayloadHandlerEvent event) {
        var registrar = event.registrar(Totelum.ID).versioned("1");
        if (!Registrar.used()) registrar = registrar.optional();
        registrar.play(ID, buf -> new Payload(read(buf)), handlers -> handlers
                .server((payload, context) -> context.workHandler().execute(() -> context.player()
                        .ifPresent(p -> Channel.receiveOnServer(new PlayerImpl(p), payload.data))))
                .client((payload, context) -> context.workHandler().execute(() -> Channel.receiveOnClient(payload.data))));
    }

    static void toServer(byte[] data) {
        if (Here.heard()) PacketDistributor.SERVER.noArg().send(new Payload(data));
    }

    static void toPlayer(ServerPlayer player, byte[] data) {
        PacketDistributor.PLAYER.with(player).send(new Payload(data));
    }
    *///?}

    // ------------------------------------------------------------------- Forge
    //? if forge || (neoforge && <1.20.4) {
    /*static final class Message {
        final byte[] data;

        Message(byte[] data) {
            this.data = data;
        }

        static void write(Message m, FriendlyByteBuf buf) {
            buf.writeBytes(m.data);
        }

        static Message decode(FriendlyByteBuf buf) {
            return new Message(read(buf));
        }
    }
    *///?}
    //? if forge && >=1.20.2 {
    /*private static final SimpleChannel CHANNEL = ChannelBuilder.named(ID).networkProtocolVersion(1).acceptedVersions(Network::accepts).simpleChannel();

    private static boolean accepts(net.minecraftforge.network.Channel.VersionTest.Status status, int version) {
        return status == net.minecraftforge.network.Channel.VersionTest.Status.PRESENT ? version == 1 : !Registrar.used();
    }

    static void init() {
        CHANNEL.messageBuilder(Message.class, 0).encoder(Message::write).decoder(Message::decode)
                .consumerMainThread(Network::handle).add();
    }

    private static void handle(Message m, CustomPayloadEvent.Context context) {
        if (context.isServerSide()) Channel.receiveOnServer(new PlayerImpl(context.getSender()), m.data);
        else Channel.receiveOnClient(m.data);
    }

    static void toServer(byte[] data) {
        if (Here.heard()) CHANNEL.send(new Message(data), PacketDistributor.SERVER.noArg());
    }

    static void toPlayer(ServerPlayer player, byte[] data) {
        CHANNEL.send(new Message(data), PacketDistributor.PLAYER.with(player));
    }
    *///?}
    //? if neoforge && <1.20.4 {
    /*private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(ID, () -> "1", Network::accepts, Network::accepts);

    // The versions of this channel are numbers. If the other side does not have it, NeoForge asks with words of its own.
    private static boolean accepts(String version) {
        return version.equals("1") || !Registrar.used() && !version.matches("\\d+");
    }

    static void init() {
        CHANNEL.registerMessage(0, Message.class, Message::write, Message::decode, Network::handle);
    }

    private static void handle(Message m, NetworkEvent.Context context) {
        context.enqueueWork(() -> {
            if (context.getSender() != null) Channel.receiveOnServer(new PlayerImpl(context.getSender()), m.data);
            else Channel.receiveOnClient(m.data);
        });
        context.setPacketHandled(true);
    }

    static void toServer(byte[] data) {
        if (Here.heard()) CHANNEL.sendToServer(new Message(data));
    }

    static void toPlayer(ServerPlayer player, byte[] data) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new Message(data));
    }
    *///?}

    //? if forge && <1.20.2 {
    /*private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(ID, () -> "1", Network::accepts, Network::accepts);

    // The versions of this channel are numbers. If the other side does not have it, Forge asks with words of its own.
    private static boolean accepts(String version) {
        return version.equals("1") || !Registrar.used() && !version.matches("\\d+");
    }

    static void init() {
        CHANNEL.registerMessage(0, Message.class, Message::write, Message::decode, Network::handle);
    }

    private static void handle(Message m, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            if (context.getSender() != null) Channel.receiveOnServer(new PlayerImpl(context.getSender()), m.data);
            else Channel.receiveOnClient(m.data);
        });
        context.setPacketHandled(true);
    }

    static void toServer(byte[] data) {
        if (Here.heard()) CHANNEL.sendToServer(new Message(data));
    }

    static void toPlayer(ServerPlayer player, byte[] data) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new Message(data));
    }
    *///?}
}