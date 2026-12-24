package totelumarpinades.registries.api;

import java.util.function.Consumer;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** Handle to a registered object. The object exists once the loader has opened its registry. */
public final class Entry<T> implements Supplier<T> {
    private final String registry;
    private final String modId;
    private final String name;
    private final List<Consumer<? super T>> waiting = new ArrayList<>();
    private volatile T value;

    Entry(String registry, String modId, String name) {
        this.registry = registry;
        this.modId = modId;
        this.name = name;
    }

    public String registry() {
        return registry;
    }

    public String modId() {
        return modId;
    }

    public String name() {
        return name;
    }

    public String id() {
        return modId + ":" + name;
    }

    public boolean isPresent() {
        return value != null;
    }

    /** The native object (Item, Block...). Throws if the registry has not been opened yet. */
    @Override
    public T get() {
        T v = value;
        if (v == null) throw new IllegalStateException(id() + " is not registered yet in " + registry);
        return v;
    }

    /** Runs the action as soon as the object exists, or right now if it already does. */
    public void whenReady(Consumer<? super T> action) {
        synchronized (waiting) {
            if (value == null) {
                waiting.add(action);
                return;
            }
        }
        action.accept(value);
    }

    /** Library use only. */
    public void bind(T object) {
        if (object == null) throw new NullPointerException("The factory of " + id() + " returned null");
        List<Consumer<? super T>> pending;
        synchronized (waiting) {
            if (value != null) throw new IllegalStateException(id() + " was registered twice");
            value = object;
            pending = new ArrayList<>(waiting);
            waiting.clear();
        }
        pending.forEach(a -> a.accept(object));
    }

    @Override
    public String toString() {
        return registry + "/" + id();
    }
}