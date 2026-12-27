package totelumarpinades.registries.internal;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The large images that are in the graphics card. Each one is only as sharp as it is seen, and those that nobody has drawn
 * for a while leave it. Except {@link #limit}, all of this only from the thread that draws.
 *
 * @param <T> how the game calls a texture
 */
public abstract class Album<T> {
    /** A large image in the graphics card or on its way there. */
    public interface Image {
        /** It can be drawn, although it may still lack detail. */
        boolean seen();

        /** Pixels of the longest side of what is there. */
        int side();

        /** It does not exist or it is broken. The log has already said it. */
        boolean missing();

        /** What it takes in the graphics card. */
        long bytes();

        /** While it is used, each frame. @param side how many pixels its longest side needs now */
        void want(int side);

        /** Lets its finest level go. It comes back if it is wanted. @return if it could */
        boolean shrink();

        /** Nobody wants it any more: out of the graphics card. */
        void leave();
    }

    private static final long SECOND = 1_000_000_000L;

    private static final class Page<T> {
        final T name;
        final Image image;
        long used;
        /** Pixels a side that it has needed: since the last look, and between the two before. */
        int need, needed;
        int most = Integer.MAX_VALUE;
        /** Something draws it without waiting for it: it would turn brown for a moment every time it came back. */
        boolean stays;

        Page(T name, Image image) {
            this.name = name;
            this.image = image;
        }
    }

    private final Map<String, Page<T>> known = new HashMap<>();
    /** Longest side that each mod wants. */
    private final Map<String, Integer> limits = new ConcurrentHashMap<>();
    private volatile boolean stale;
    private long next;

    protected abstract T name(String id);

    /**
     * Hands it to the game.
     *
     * @param exact its numbers mean something, such as heights
     * @param most  longest side, or 0 for what suits this graphics card
     */
    protected abstract Image open(T name, boolean exact, int most);

    /** Of the graphics card, in megabytes. */
    protected abstract int memory();

    /** For what is drawn without waiting for it. */
    public final T of(String id) {
        Page<T> p = known(id, false, 4096);
        p.stays = true;
        return p.name;
    }

    /**
     * Null until it can be seen: meanwhile, better nothing than something brown. Asking is what brings it.
     *
     * @param side how many pixels a side it needs to look sharp now
     */
    public final T over(String id, boolean exact, int side) {
        Page<T> p = known(id, exact, side);
        return p.image.seen() ? p.name : null;
    }

    private Page<T> known(String id, boolean exact, int side) {
        Page<T> p = known.get(id);
        if (p == null) {
            int cut = id.indexOf(':');
            Integer most = limits.get(cut < 0 ? "minecraft" : id.substring(0, cut));
            T name = name(id);
            p = new Page<>(name, open(name, exact, most == null ? 0 : most));
            known.put(id, p);
        }
        p.used = System.nanoTime();
        p.need = Math.max(p.need, side);
        p.image.want(Math.min(side, p.most));
        return p;
    }

    /** From any thread. */
    public final void limit(String modId, int pixels) {
        Integer before = limits.put(modId, pixels);
        if (before == null || before != pixels) stale = true;
    }

    /** Every tick: takes away what is not used. */
    public final void tidy() {
        if (stale) forget();
        long now = System.nanoTime();
        if (known.isEmpty() || now - next < 0) return;
        next = now + 10 * SECOND;
        long all = 0, room = Math.max(192, Math.min(1536, memory() / 5)) * 1048576L;
        for (Iterator<Page<T>> i = known.values().iterator(); i.hasNext(); ) {
            Page<T> p = i.next();
            // Those that are missing stay, so that the log says it only once.
            if (!p.image.missing() && now - p.used > (p.stays ? 600 : 120) * SECOND) {
                p.image.leave();
                i.remove();
                continue;
            }
            // Nobody has seen it so close for a while.
            if (p.image.side() >= 2 * Math.max(p.need, p.needed)) p.image.shrink();
            p.needed = p.need;
            p.need = 0;
            all += p.image.bytes();
        }
        if (all < room / 2) for (Page<T> p : known.values()) p.most = Integer.MAX_VALUE;
        if (all <= room) return;
        // There are too many: first the farthest ones lose sharpness.
        List<Page<T>> far = new ArrayList<>(known.values());
        far.sort(Comparator.comparingInt(p -> p.needed));
        for (Page<T> p : far) {
            long before = p.image.bytes();
            if (all > room && p.image.shrink()) p.most = p.image.side();
            all += p.image.bytes() - before;
        }
    }

    /** The resource packs have changed: all of them are read again. */
    public final void forget() {
        stale = false;
        for (Page<T> p : known.values()) p.image.leave();
        known.clear();
    }
}
