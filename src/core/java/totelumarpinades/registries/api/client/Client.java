package totelumarpinades.registries.api.client;

import totelumarpinades.registries.api.Entry;
import totelumarpinades.registries.api.EntityRef;
import totelumarpinades.registries.api.Event;
import totelumarpinades.registries.api.ItemRef;
import totelumarpinades.registries.api.PlayerRef;
import totelumarpinades.registries.internal.ClientBridge;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Function;

/**
 * Everything that only exists on the client. Use it during mod initialization and only when
 * {@link totelumarpinades.registries.api.Platform#isClient()} is true.
 *
 * @since 1.1.0
 */
public final class Client {
    @FunctionalInterface
    public interface Hud {
        void draw(Canvas canvas, float partialTick);
    }

    /** End of every client tick, 20 times per second, also in menus. */
    public static final Event<Runnable> TICK = new Event<>();
    /** Drawn over the game, under any open screen. Not called with the HUD hidden. */
    public static final Event<Hud> HUD = new Event<>();

    @FunctionalInterface
    public interface InventoryPart {
        /** @param left where the picture of the inventory begins, wherever it is @param mouseX far away if the mouse carries something */
        void draw(Canvas canvas, int left, int top, int mouseX, int mouseY);
    }

    /** Drawn on the survival inventory, under its items; in 1.12.2, over them. @since 1.3.0 */
    public static final Event<InventoryPart> INVENTORY = new Event<>();

    /** The resource packs have changed or have been loaded again. Textures read before may be old. */
    public static final Event<Runnable> RESOURCES_RELOADED = new Event<>();

    private static final List<HeldControl> CONTROLS = new CopyOnWriteArrayList<>();

    private Client() {
    }

    /**
     * Adds a key to the controls menu. Its name is translated with "key.(mod id).(name)".
     *
     * @param defaultKey the key as Minecraft names it, without "key.keyboard.": "r", "left.alt", "f6"
     */
    public static KeyRef key(String modId, String name, String defaultKey) {
        return ClientBridge.get().key(modId, name, defaultKey);
    }

    /** Draws this item with a mesh. Its JSON model still sets the position in each view. */
    public static void mesh(Entry<Object> item, ItemMesh mesh) {
        ClientBridge.get().mesh(item, mesh);
    }

    /** Draws this item with a mesh on whoever wears it. See {@link totelumarpinades.registries.api.ItemSpec#wear}. @since 1.2.0 */
    public static void wear(Entry<Object> item, WearMesh mesh) {
        ClientBridge.get().wear(item, mesh);
    }

    /** Draws the creatures of this type. @since 1.2.0 */
    public static void creature(Entry<Object> type, CreatureDrawer drawer) {
        ClientBridge.get().creature(type, drawer);
    }

    /**
     * The longest side, in pixels, of the textures that a mod gives to its creatures and meshes: larger ones are shrunk
     * while they are read. With 0, as it starts, it depends on the memory of the graphics card. Call it before drawing.
     *
     * @since 1.2.0
     */
    public static void textureLimit(String modId, int pixels) {
        ClientBridge.get().textureLimit(modId, pixels);
    }

    /**
     * Creates or replaces a texture. Its id serves on the screens and in {@link ItemMesh.Layers#draw}; creatures, clothes and what
     * is seen from both sides only take images of the resource packs. Null deletes it.
     */
    public static void texture(String id, Pixels pixels) {
        ClientBridge.get().texture(id, pixels);
    }

    /** Reads an image of the game or of a mod, with the resource packs applied. Null if it does not exist. */
    public static Pixels readTexture(String id) {
        return ClientBridge.get().readTexture(id);
    }

    /** Chooses the texture of each iron golem. Null keeps the normal one. Called every frame: it must be fast. */
    public static void golemTexture(Function<EntityRef, String> texture) {
        ClientBridge.get().golemTexture(texture);
    }

    public static String translate(String key, Object... args) {
        return ClientBridge.get().translate(key, args);
    }

    /** Only one mod can handle each item: the first one that accepts it. */
    public static void control(HeldControl control) {
        CONTROLS.add(control);
    }

    /** Library use only. Null if the game handles the item as usual. */
    public static HeldControl controlOf(ItemRef stack) {
        if (CONTROLS.isEmpty() || stack.isEmpty()) return null;
        for (HeldControl c : CONTROLS) if (c.handles(stack)) return c;
        return null;
    }

    /** The attack button is held, with no screen open. */
    public static boolean attackDown() {
        return isPlaying() && ClientBridge.get().attackDown();
    }

    /** The use button is held, with no screen open. */
    public static boolean useDown() {
        return isPlaying() && ClientBridge.get().useDown();
    }

    /** Turns the view of the local player, in degrees. Negative pitch looks up. */
    public static void turn(float yaw, float pitch) {
        ClientBridge.get().turn(yaw, pitch);
    }

    /** Plays a sound only for the local player, wherever it is. */
    public static void sound(String id, float volume, float pitch) {
        ClientBridge.get().sound(id, volume, pitch);
    }

    /** Plays a sound at a place, only for the local player. The range grows with volumes over 1: 16 blocks each. */
    public static void soundAt(String id, double x, double y, double z, float volume, float pitch) {
        ClientBridge.get().soundAt(id, x, y, z, volume, pitch);
    }

    /** Adds a soft cloud to the world. It copies it. Nothing appears if the player has turned the particles off. @since 1.2.0 */
    public static void puff(Puff puff) {
        ClientBridge.get().puff(puff);
    }

    public static void open(UiScreen screen) {
        ClientBridge.get().open(screen);
    }

    public static void closeScreen() {
        ClientBridge.get().open(null);
    }

    /** True while playing with no screen open. */
    public static boolean isPlaying() {
        return ClientBridge.get().isPlaying();
    }

    /** If {@link HeldControl#arms} works in this version. Not in 1.12.2. */
    public static boolean posesArms() {
        return ClientBridge.get().posesArms();
    }

    /** How the local player looks, or null in the menus. */
    public static Skin skin() {
        return ClientBridge.get().skin();
    }

    /** The local player, or null in the menus. */
    public static PlayerRef player() {
        return ClientBridge.get().player();
    }
}
