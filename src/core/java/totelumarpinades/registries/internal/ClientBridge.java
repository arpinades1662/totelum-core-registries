package totelumarpinades.registries.internal;

import totelumarpinades.registries.api.EntityRef;
import totelumarpinades.registries.api.Entry;
import totelumarpinades.registries.api.PlayerRef;
import totelumarpinades.registries.api.client.CreatureDrawer;
import totelumarpinades.registries.api.client.ItemMesh;
import totelumarpinades.registries.api.client.KeyRef;
import totelumarpinades.registries.api.client.Pixels;
import totelumarpinades.registries.api.client.Puff;
import totelumarpinades.registries.api.client.Skin;
import totelumarpinades.registries.api.client.UiScreen;
import totelumarpinades.registries.api.client.WearMesh;

import java.util.function.Function;

/** The client half of {@link Bridge}. Apart, so that a dedicated server never loads client classes. */
public interface ClientBridge {
    static ClientBridge get() {
        return Holder.INSTANCE;
    }

    KeyRef key(String modId, String name, String defaultKey);

    void mesh(Entry<Object> item, ItemMesh mesh);

    default void wear(Entry<Object> item, WearMesh mesh) {
    }

    void texture(String id, Pixels pixels);

    Pixels readTexture(String id);

    void golemTexture(Function<EntityRef, String> texture);

    void creature(Entry<Object> type, CreatureDrawer drawer);

    default void textureLimit(String modId, int pixels) {
    }

    String translate(String key, Object... args);

    boolean attackDown();

    boolean useDown();

    void turn(float yaw, float pitch);

    void sound(String id, float volume, float pitch);

    void soundAt(String id, double x, double y, double z, float volume, float pitch);

    default void puff(Puff puff) {
    }

    /** Null closes the current screen. */
    void open(UiScreen screen);

    boolean isPlaying();

    PlayerRef player();

    Skin skin();

    boolean posesArms();

    final class Holder {
        private static final ClientBridge INSTANCE = load();

        private Holder() {
        }

        private static ClientBridge load() {
            if (!Bridge.get().platform().isClient()) throw new IllegalStateException("Client API used on a dedicated server");
            try {
                return (ClientBridge) Class.forName("totelumarpinades.registries.impl.client.ClientBridgeImpl").getDeclaredConstructor().newInstance();
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Totelum Core Registries is not installed correctly", e);
            }
        }
    }
}
