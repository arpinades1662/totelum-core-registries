package totelumarpinades.registries.api.client;

/** Draws on a screen or on the HUD, in scaled pixels. Colors are ARGB. */
public interface Canvas {
    int width();

    int height();

    /**
     * Screen pixels that take each unit of this canvas, from the GUI scale of the options. An image made with this in mind
     * is as sharp as the screen.
     *
     * @since 1.2.0
     */
    default int scale() {
        return 1;
    }

    void fill(int x, int y, int width, int height, int argb);

    void gradient(int x, int y, int width, int height, int topArgb, int bottomArgb);

    /** Text that is already translated. */
    void text(String text, int x, int y, int argb, boolean shadow);

    int textWidth(String text);

    String translate(String key, Object... args);

    /** Part of a texture. For example "mymod:textures/gui/table.png". */
    void image(String texture, int x, int y, int width, int height, float u, float v, int regionWidth, int regionHeight, int textureWidth, int textureHeight);

    /** A box with lines next to the mouse, over everything else. Only on screens. @since 1.3.0 */
    default void tooltip(java.util.List<String> lines) {
    }

    /** The icon of an item. Does nothing if the item does not exist in this version. */
    void item(String id, int x, int y);
}
