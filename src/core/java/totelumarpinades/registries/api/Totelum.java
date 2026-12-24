package totelumarpinades.registries.api;

import totelumarpinades.registries.internal.Bridge;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Entry point of the library. Call {@link #mod(String)} once from your mod initializer. */
public final class Totelum {
    /** Mod id of the library itself. */
    public static final String ID = "totelumregistries";

    private static final Map<String, ModContext> MODS = new ConcurrentHashMap<>();

    private Totelum() {
    }

    /** Returns the context of a mod; the same id always returns the same instance. */
    public static ModContext mod(String modId) {
        return MODS.computeIfAbsent(modId, ModContext::new);
    }

    public static Platform platform() {
        return Bridge.get().platform();
    }
}