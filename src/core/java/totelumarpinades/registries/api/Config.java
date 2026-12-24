package totelumarpinades.registries.api;

import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Settings the player can edit. Declare the values first and then call {@link #load()}.
 *
 * <p>Wrong or missing values go back to their default and the file is rewritten with its comments.
 */
public final class Config {
    /** One setting. */
    public static final class Value<T> implements Supplier<T> {
        private final String key;
        private final T fallback;
        private final String comment;
        private final Function<String, T> parser;
        private T current;

        private Value(String key, T fallback, String comment, Function<String, T> parser) {
            this.key = key;
            this.fallback = fallback;
            this.comment = comment;
            this.parser = parser;
            this.current = fallback;
        }

        @Override
        public T get() {
            return current;
        }

        /** Changes the value in memory; call {@link Config#save()} to keep it. */
        public void set(T value) {
            this.current = parser.apply(String.valueOf(value));
        }

        private void read(String text) {
            current = fallback;
            if (text == null) return;
            try {
                current = parser.apply(text.trim());
            } catch (IllegalArgumentException wrong) {
                current = fallback;
            }
        }
    }

    private final Path file;
    private final List<Value<?>> values = new ArrayList<>();

    public Config(Path file) {
        this.file = file;
    }

    private <T> Value<T> add(Value<T> v) {
        if (!v.key.matches("[A-Za-z0-9_.-]+")) throw new IllegalArgumentException("Bad config key: " + v.key);
        for (Value<?> other : values) {
            if (other.key.equals(v.key)) throw new IllegalArgumentException("Repeated config key: " + v.key);
        }
        values.add(v);
        return v;
    }

    public Value<Boolean> bool(String key, boolean fallback, String comment) {
        return add(new Value<>(key, fallback, comment, s -> {
            if (s.equalsIgnoreCase("true")) return true;
            if (s.equalsIgnoreCase("false")) return false;
            throw new IllegalArgumentException(s);
        }));
    }

    /** Values outside the range are moved to the nearest limit. */
    public Value<Integer> integer(String key, int fallback, int min, int max, String comment) {
        return add(new Value<>(key, fallback, comment + " (" + min + " to " + max + ")",
                s -> Math.max(min, Math.min(max, Integer.parseInt(s)))));
    }

    /** Values outside the range are moved to the nearest limit. */
    public Value<Double> decimal(String key, double fallback, double min, double max, String comment) {
        return add(new Value<>(key, fallback, comment + " (" + min + " to " + max + ")", s -> {
            double d = Double.parseDouble(s);
            if (Double.isNaN(d)) throw new IllegalArgumentException(s);
            return Math.max(min, Math.min(max, d));
        }));
    }

    public Value<String> text(String key, String fallback, String comment) {
        return add(new Value<>(key, fallback, comment, s -> s));
    }

    public Config load() {
        Properties p = new Properties();
        if (Files.exists(file)) {
            try (Reader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                p.load(r);
            } catch (IOException e) {
                throw new UncheckedIOException("Cannot read " + file, e);
            }
        }
        for (Value<?> v : values) v.read(p.getProperty(v.key));
        save();
        return this;
    }

    public void save() {
        StringBuilder text = new StringBuilder();
        for (Value<?> v : values) {
            for (String line : v.comment.split("\n")) text.append("# ").append(line).append('\n');
            text.append("# Default: ").append(escape(String.valueOf(v.fallback))).append('\n');
            text.append(v.key).append('=').append(escape(String.valueOf(v.current))).append("\n\n");
        }
        try {
            Files.createDirectories(file.toAbsolutePath().getParent());
            Files.write(file, text.toString().getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot write " + file, e);
        }
    }

    private static String escape(String s) {
        return s.replace("\\", "\\\\").replace("\n", "\\n").replace("\r", "\\r");
    }
}