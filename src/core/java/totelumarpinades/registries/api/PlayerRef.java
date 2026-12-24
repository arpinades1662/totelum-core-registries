package totelumarpinades.registries.api;

import java.util.UUID;

/** A player, the same in every version. */
public interface PlayerRef {
    String name();

    UUID uuid();

    /** Shows plain text in the chat. */
    void sendMessage(String text);

    /** Shows a translated line in the chat. */
    void sendTranslated(String key, Object... args);

    /** The native player object. */
    Object raw();
}