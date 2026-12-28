package totelumarpinades.registries.api;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * What happens to living entities, always on the server. Listeners are registered per entity type, so the rest cost nothing.
 *
 * @since 1.1.0
 */
public final class EntityEvents {
    @FunctionalInterface
    public interface Listener {
        void accept(EntityRef entity);
    }

    @FunctionalInterface
    public interface Hurt {
        /** Returns the damage it should take; 0 or less cancels the hit. */
        float change(EntityRef target, Hit hit, float amount);
    }

    @FunctionalInterface
    public interface Death {
        void accept(EntityRef dead, EntityRef killer);
    }

    @FunctionalInterface
    public interface Drops {
        /**
         * Returns true if it has dropped its own things and those of its loot table must not appear. What it carried,
         * such as a saddle or a chest, falls anyway.
         */
        boolean replace(EntityRef dead);
    }

    /** Where the damage comes from. */
    public static final class Hit {
        /** Null if nobody did it. */
        public final EntityRef attacker;
        public final boolean fire;
        public final boolean projectile;
        public final boolean magic;
        public final boolean lightning;

        public Hit(EntityRef attacker, boolean fire, boolean projectile, boolean magic, boolean lightning) {
            this.attacker = attacker;
            this.fire = fire;
            this.projectile = projectile;
            this.magic = magic;
            this.lightning = lightning;
        }
    }

    /** For {@link #hurt}, {@link #death} and {@link #drops}: every living entity. */
    public static final String ANY = "*";

    private static final Event<Listener> APPEAR = new Event<>();
    private static final Map<String, Event<Listener>> TICK = new ConcurrentHashMap<>();
    private static final Map<String, Event<Hurt>> HURT = new ConcurrentHashMap<>();
    private static final Map<String, Event<Death>> DEATH = new ConcurrentHashMap<>();
    private static final Map<String, Event<Drops>> DROPS = new ConcurrentHashMap<>();

    private EntityEvents() {
    }

    /**
     * A living thing that is not a player has come into the world, at the end of that same tick: the game and the other mods
     * have already given it what they had to. Also each time that it loads again, so mark it with a tag.
     *
     * @since 1.3.0
     */
    public static void appear(Listener listener) {
        APPEAR.register(listener);
    }

    /** Library use only. */
    public static void fireAppear(EntityRef e) {
        APPEAR.fire(x -> x.accept(e));
    }

    /** End of every tick of the entity. In 1.12.2, its beginning. */
    public static void tick(String type, Listener listener) {
        TICK.computeIfAbsent(type, k -> new Event<>()).register(listener);
    }

    /** Before the armor counts. */
    public static void hurt(String type, Hurt listener) {
        HURT.computeIfAbsent(type, k -> new Event<>()).register(listener);
    }

    /** The killer is null if nobody did it. */
    public static void death(String type, Death listener) {
        DEATH.computeIfAbsent(type, k -> new Event<>()).register(listener);
    }

    public static void drops(String type, Drops listener) {
        DROPS.computeIfAbsent(type, k -> new Event<>()).register(listener);
    }

    /** Library use only. */
    public static boolean ticks(String type) {
        return TICK.containsKey(type);
    }

    /** Library use only. */
    public static boolean hurts(String type) {
        return HURT.containsKey(type) || HURT.containsKey(ANY);
    }

    /** Library use only. */
    public static void fireTick(EntityRef e) {
        Event<Listener> l = TICK.get(e.type());
        if (l != null) l.fire(x -> x.accept(e));
    }

    /** Library use only. */
    public static float fireHurt(EntityRef e, Hit hit, float amount) {
        float[] left = {amount};
        for (String type : new String[]{e.type(), ANY}) {
            Event<Hurt> l = HURT.get(type);
            if (l != null) l.fire(x -> { if (left[0] > 0) left[0] = x.change(e, hit, left[0]); });
        }
        return left[0];
    }

    /** Library use only. */
    public static void fireDeath(EntityRef e, EntityRef killer) {
        for (String type : new String[]{e.type(), ANY}) {
            Event<Death> l = DEATH.get(type);
            if (l != null) l.fire(x -> x.accept(e, killer));
        }
    }

    /** Library use only. */
    public static boolean fireDrops(EntityRef e) {
        boolean replaced = false;
        for (String type : new String[]{e.type(), ANY}) {
            Event<Drops> l = DROPS.get(type);
            if (l != null && !l.allows(x -> !x.replace(e))) replaced = true;
        }
        return replaced;
    }
}