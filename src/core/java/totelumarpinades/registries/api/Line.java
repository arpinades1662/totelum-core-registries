package totelumarpinades.registries.api;

/**
 * A translated text to put inside another one, as one of its arguments.
 *
 * @since 1.2.0
 */
public final class Line {
    public final String key;
    public final Object[] args;

    private Line(String key, Object[] args) {
        this.key = key;
        this.args = args;
    }

    public static Line of(String key, Object... args) {
        return new Line(key, args);
    }
}
