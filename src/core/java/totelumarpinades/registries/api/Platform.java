package totelumarpinades.registries.api;

import java.nio.file.Path;

/** Facts about the running game. */
public interface Platform {
    /** "fabric", "forge" or "neoforge". */
    String loader();

    /** For example "1.20.1". */
    String minecraftVersion();

    /** True on a physical client, including its integrated server. */
    boolean isClient();

    boolean isDevelopment();

    boolean isModLoaded(String modId);

    Path configDir();
}