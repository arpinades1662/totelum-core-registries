package totelumarpinades.registries.api.client;

/** A key the player can change in the controls menu. */
public interface KeyRef {
    boolean isDown();

    /** True once for each press since the last call. */
    boolean wasPressed();

    /** Name of the key it is bound to now, already translated. */
    String boundTo();
}
