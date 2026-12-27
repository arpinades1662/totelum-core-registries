package totelumarpinades.registries.api;

import totelumarpinades.registries.internal.Bridge;

import java.util.function.Predicate;

/**
 * Describes a living creature. Finish with {@link #register()}. It has no behaviour of its own: everything it does
 * comes from its {@link CreatureMind}, and what it looks like from its drawer (see the client API).
 *
 * @since 1.2.0
 */
public final class CreatureSpec {
    /** Where it moves without drowning or falling. */
    public enum Medium { LAND, AMPHIBIOUS, WATER, AIR }

    /** Creates the mind of each animal when it appears or loads. Server only. */
    @FunctionalInterface
    public interface Birth {
        CreatureMind create(CreatureRef body);
    }

    private final ModContext mod;
    private final String name;
    private float width = 0.9f;
    private float height = 0.9f;
    private float eyes = 0.8f;
    private float view = 2f;
    private int tracking = 96;
    private double health = 20;
    private double damage = 2;
    private double armor;
    private double steadiness;
    private double weight;
    private float step = 1f;
    private Medium medium = Medium.LAND;
    private Predicate<String> takes = id -> false;
    private Birth birth;

    CreatureSpec(ModContext mod, String name) {
        this.mod = mod;
        this.name = name;
    }

    /** What can be hit and what bumps into blocks, in blocks. */
    public CreatureSpec size(float width, float height) {
        if (width <= 0 || height <= 0) throw new IllegalArgumentException("Size must be positive: " + width + " x " + height);
        this.width = width;
        this.height = height;
        return this;
    }

    public CreatureSpec eyeHeight(float eyes) {
        this.eyes = eyes;
        return this;
    }

    /** Farthest point of the drawing from the center, so that it is not hidden too early. */
    public CreatureSpec viewRadius(float blocks) {
        this.view = blocks;
        return this;
    }

    /** From how far the players receive it, in blocks. */
    public CreatureSpec tracking(int blocks) {
        this.tracking = Math.max(16, blocks);
        return this;
    }

    public CreatureSpec health(double health) {
        this.health = health;
        return this;
    }

    public CreatureSpec damage(double damage) {
        this.damage = damage;
        return this;
    }

    public CreatureSpec armor(double armor) {
        this.armor = armor;
        return this;
    }

    /** From 0, any hit pushes it, to 1, nothing moves it. */
    public CreatureSpec steadiness(double share) {
        this.steadiness = share;
        return this;
    }

    /**
     * What it weighs at size 1, in kilograms; at other sizes, as the cube. When two bodies touch, the heavy one
     * moves the light one. Without it, as its measures say.
     */
    public CreatureSpec weight(double kilograms) {
        this.weight = kilograms;
        return this;
    }

    /** What it climbs without jumping, in blocks. */
    public CreatureSpec step(float height) {
        this.step = height;
        return this;
    }

    public CreatureSpec medium(Medium medium) {
        this.medium = medium;
        return this;
    }

    /**
     * Ids of the items that it may take from the hand. Who clicks on it with one of them does not use it as usual at
     * the same time: without this, who feeds it also eats.
     */
    public CreatureSpec takes(Predicate<String> items) {
        this.takes = items;
        return this;
    }

    public CreatureSpec mind(Birth birth) {
        this.birth = birth;
        return this;
    }

    public Entry<Object> register() {
        if (birth == null) throw new IllegalStateException(name + " has no mind");
        return mod.register(RegistryIds.ENTITY_TYPE, name, () -> Bridge.get().createCreature(this));
    }

    public String modId() { return mod.id(); }
    public String name() { return name; }
    public String id() { return mod.id() + ":" + name; }
    public float width() { return width; }
    public float height() { return height; }
    public float eyeHeight() { return eyes; }
    public float viewRadius() { return view; }
    public int tracking() { return tracking; }
    public double health() { return health; }
    public double damage() { return damage; }
    public double armor() { return armor; }
    public double steadiness() { return steadiness; }
    public double weight() { return weight > 0 ? weight : width * width * height * 270; }
    public float step() { return step; }
    public Medium medium() { return medium; }
    public Predicate<String> takes() { return takes; }
    public Birth birth() { return birth; }
}
