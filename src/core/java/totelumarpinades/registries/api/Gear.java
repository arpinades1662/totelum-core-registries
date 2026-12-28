package totelumarpinades.registries.api;

import totelumarpinades.registries.internal.Bridge;

import java.util.List;

/**
 * What an item is worth in a fight, whatever mod it comes from: it is read from its attributes, not from a list.
 *
 * @since 1.3.0
 */
public final class Gear {
    public enum Kind {
        ARMOR, MELEE,
        /** Pickaxes, shovels and hoes: they hurt, but they are not weapons. */
        TOOL,
        BOW, CROSSBOW, TRIDENT, OTHER
    }

    public final String id;
    public final Kind kind;
    /** Where it is worn; the main hand for everything that is not armor. */
    public final GearSlot slot;
    public final double armor;
    public final double toughness;
    /** What it adds to the damage of a blow. */
    public final double damage;
    /** Blows per second of a player who holds it. */
    public final double speed;
    /** The same for all the pieces of a set: its armor material. */
    public final String family;
    /** Sum of the levels of its enchantments. */
    public final int enchantments;
    /** The rarest things: the mace, or what the bosses of many mods leave. */
    public final boolean epic;

    public Gear(String id, Kind kind, GearSlot slot, double armor, double toughness, double damage, double speed, String family, int enchantments, boolean epic) {
        this.id = id;
        this.kind = kind;
        this.slot = slot;
        this.armor = armor;
        this.toughness = toughness;
        this.damage = damage;
        this.speed = speed;
        this.family = family;
        this.enchantments = enchantments;
        this.epic = epic;
    }

    /** With what this very stack has gained: enchantments that change attributes, affixes... Never null. */
    public static Gear of(ItemRef stack) {
        return Bridge.get().gear(stack);
    }

    /** Every item of the game that is of any {@link Kind} but OTHER. It looks at them all: ask once. */
    public static List<Gear> all() {
        return Bridge.get().allGear();
    }
}