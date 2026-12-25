package totelumarpinades.registries.api.client;

/**
 * How the local player looks, to draw its arms.
 *
 * @since 1.1.0
 */
public final class Skin {
    /** 64x64, for {@link ItemMesh.Layers#draw}. */
    public final String texture;
    /** With arms three pixels wide instead of four. */
    public final boolean slim;
    /** The outer layer of each arm, that the player can hide in the options. */
    public final boolean rightSleeve;
    public final boolean leftSleeve;

    public Skin(String texture, boolean slim, boolean rightSleeve, boolean leftSleeve) {
        this.texture = texture;
        this.slim = slim;
        this.rightSleeve = rightSleeve;
        this.leftSleeve = leftSleeve;
    }
}