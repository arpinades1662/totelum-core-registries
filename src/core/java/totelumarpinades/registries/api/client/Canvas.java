package totelumarpinades.registries.api.client;

/** Draws on a screen or on the HUD, in scaled pixels. Colors are ARGB. */
public interface Canvas {
    int width();

    int height();

    void fill(int x, int y, int width, int height, int argb);

    void gradient(int x, int y, int width, int height, int topArgb, int bottomArgb);

    /** Text that is already translated. */
    void text(String text, int x, int y, int argb, boolean shadow);

    int textWidth(String text);

    String translate(String key, Object... args);

    /** Part of a texture. For example "mymod:textures/gui/table.png". */
    void image(String texture, int x, int y, int width, int height, float u, float v, int regionWidth, int regionHeight, int textureWidth, int textureHeight);

    /** The icon of an item. Does nothing if the item does not exist in this version. */
    void item(String id, int x, int y);
}
