package totelumarpinades.registries.api;

import totelumarpinades.registries.internal.Bridge;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/**
 * Messages between client and server. Handlers run on the game thread.
 *
 * <p>Never trust what a client sends: check it in the handler.
 */
public final class Channel {
    /** Largest message a client can send. */
    public static final int MAX_TO_SERVER = 30_000;
    /** Largest message the server can send. */
    public static final int MAX_TO_CLIENT = 1_000_000;

    private static final Map<String, Channel> ALL = new ConcurrentHashMap<>();

    @FunctionalInterface
    public interface ServerHandler {
        void receive(PlayerRef sender, ByteReader data);
    }

    private final String id;
    private volatile ServerHandler onServer;
    private volatile Consumer<ByteReader> onClient;

    private Channel(String id) {
        this.id = id;
    }

    static Channel of(String id) {
        return ALL.computeIfAbsent(id, Channel::new);
    }

    public String id() {
        return id;
    }

    /** What to do on the server with a message from a client. */
    public Channel onServer(ServerHandler handler) {
        this.onServer = handler;
        return this;
    }

    /** What to do on the client with a message from the server. */
    public Channel onClient(Consumer<ByteReader> handler) {
        this.onClient = handler;
        return this;
    }

    /** Out of a game, or if the server does not have this library, nothing is sent. */
    public void sendToServer(Consumer<ByteWriter> message) {
        Bridge.get().sendToServer(pack(id, message, MAX_TO_SERVER));
    }

    /** If the player does not have this library, it is not delivered. */
    public void sendToPlayer(PlayerRef player, Consumer<ByteWriter> message) {
        Bridge.get().sendToPlayer(player.raw(), pack(id, message, MAX_TO_CLIENT));
    }

    static byte[] pack(String id, Consumer<ByteWriter> message, int max) {
        ByteWriter w = new ByteWriter();
        w.writeString(id);
        message.accept(w);
        byte[] data = w.toByteArray();
        if (data.length > max) throw new IllegalArgumentException(id + ": message of " + data.length + " bytes, max " + max);
        return data;
    }

    /** Library use only. */
    public static void receiveOnServer(PlayerRef sender, byte[] data) {
        ByteReader r = new ByteReader(data);
        Channel c = ALL.get(r.readString());
        if (c != null && c.onServer != null) c.onServer.receive(sender, r);
    }

    /** Library use only. */
    public static void receiveOnClient(byte[] data) {
        ByteReader r = new ByteReader(data);
        Channel c = ALL.get(r.readString());
        if (c != null && c.onClient != null) c.onClient.accept(r);
    }
}