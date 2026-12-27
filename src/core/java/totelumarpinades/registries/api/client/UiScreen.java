package totelumarpinades.registries.api.client;

/**
 * A screen without slots of its own. To spend items, send a message through a
 * {@link totelumarpinades.registries.api.Channel} and let the server check and take them.
 */
public abstract class UiScreen {
    private int width;
    private int height;

    /** Library use only. */
    public final void resize(int width, int height) {
        this.width = width;
        this.height = height;
        layout();
    }

    public final int width() {
        return width;
    }

    public final int height() {
        return height;
    }

    /** Translation key of the title, read by the narrator. */
    public abstract String titleKey();

    /** Called when the screen opens and every time the window changes size. */
    protected void layout() {
    }

    /** Called every frame. */
    public abstract void draw(Canvas canvas, int mouseX, int mouseY, float partialTick);

    /** Called 20 times per second. */
    public void tick() {
    }

    /** Button 0 is left and 1 is right. Returns true if the click did something. */
    public boolean click(double mouseX, double mouseY, int button) {
        return false;
    }

    public boolean drag(double mouseX, double mouseY, int button, double dx, double dy) {
        return false;
    }

    public boolean scroll(double mouseX, double mouseY, double amount) {
        return false;
    }

    /**
     * A key was pressed. Returns true if it did something; Escape closes the screen if this does not take it.
     *
     * @param key its name in the game without "key.keyboard.": for example "left", "page.down", "home", "a" or "1"
     * @since 1.2.0
     */
    public boolean key(String key) {
        return false;
    }

    public void closed() {
    }

    public boolean pausesGame() {
        return false;
    }
}
