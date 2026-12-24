package totelumarpinades.registries.api;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.function.Predicate;

/** A list of listeners. They run in registration order. */
public final class Event<T> {
    private final List<T> listeners = new CopyOnWriteArrayList<>();

    public void register(T listener) {
        if (listener == null) throw new NullPointerException("listener");
        listeners.add(listener);
    }

    /** Library use only. */
    public void fire(Consumer<T> call) {
        for (T l : listeners) call.accept(l);
    }

    /** Library use only. Stops at the first listener that refuses. */
    public boolean allows(Predicate<T> call) {
        for (T l : listeners) if (!call.test(l)) return false;
        return true;
    }
}