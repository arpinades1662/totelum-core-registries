package totelumarpinades.registries.api;

import java.util.Set;
import java.util.UUID;

/**
 * An entity, the same in every version. What only living things have does nothing on the others.
 *
 * @since 1.1.0
 */
public interface EntityRef {
    enum Attribute {
        MAX_HEALTH, ATTACK_DAMAGE, MOVEMENT_SPEED, ARMOR, KNOCKBACK_RESISTANCE,
        /** Only for {@link #attribute}, {@link #baseAttribute} and {@link #modify}. @since 1.3.0 */
        ARMOR_TOUGHNESS,
        /** How far it notices others. Only for the same ones. @since 1.3.0 */
        FOLLOW_RANGE
    }

    /** What it does with what it holds. @since 1.3.0 */
    enum Arms {
        /** Nothing: it has no hands, or its magic does not need them. */
        NONE,
        MELEE, BOW, CROSSBOW, TRIDENT
    }

    enum Damage {
        /** A blow. Armor reduces it. */
        ATTACK,
        /** Goes through armor. */
        MAGIC,
        /** Like a blow, but several can land in the same half second. */
        BULLET
    }

    /** For example "minecraft:iron_golem". */
    String type();

    /** The same number on the server and its clients until the entity unloads. */
    int id();

    UUID uuid();

    WorldRef world();

    double x();

    double y();

    double z();

    double eyeY();

    float yaw();

    float pitch();

    /** Where it can be hit: minX, minY, minZ, maxX, maxY, maxZ. */
    double[] box();

    boolean isAlive();

    boolean isLiving();

    boolean isSprinting();

    /** Hostile creatures. */
    boolean isMonster();

    /** Peaceful animals of the land, such as cows. @since 1.2.0 */
    boolean isAnimal();

    /** @since 1.2.0 */
    boolean isSneaking();

    /** Null if it is not a player. */
    PlayerRef asPlayer();

    /** What lies on the ground as an item, or null if this is anything else. @since 1.2.0 */
    ItemRef stack();

    float health();

    float maxHealth();

    void setHealth(float health);

    /** Changes the base value. Ignored if this entity does not have the attribute. */
    void setAttribute(Attribute attribute, double value);

    /** The tags of the /tag command, saved with the entity. The game does not send them to the clients. */
    Set<String> tags();

    void addTag(String tag);

    void removeTag(String tag);

    /** Name given with a name tag, or an empty string. */
    String customName();

    void setCustomName(String name);

    /** Who it is attacking, or null. */
    EntityRef target();

    /** Iron golems only: built by a player, so it never attacks players. */
    boolean isPlayerCreated();

    void setPlayerCreated(boolean value);

    /** @param attacker may be null, but then armor does not reduce a blow either. Returns false if it did not take any damage. */
    boolean hurt(EntityRef attacker, Damage kind, float amount);

    void setOnFire(int seconds);

    /** @param level 0 is level I */
    void addEffect(String id, int ticks, int level);

    /**
     * Takes it to a point, as the jaws or the arms that hold it would. Call it every tick: it lets go by itself.
     * Players can only be pulled there; the rest are put there, without looking for blocks in the way. Whoever is
     * riding gets off. Server only.
     *
     * @since 1.2.0
     */
    default void hold(double x, double y, double z) {
    }

    /** A shove, in blocks per second. Server only. @since 1.2.0 */
    default void push(double x, double y, double z) {
    }

    /** Ticks that it can still go without breathing: 300 for most when they have just breathed. @since 1.2.0 */
    default int air() {
        return 300;
    }

    /** Server only. In the open air the game gives it back little by little. @since 1.2.0 */
    default void setAir(int ticks) {
    }

    // Since 1.3.0.

    /** With everything that changes it; 0 if this entity does not have it. @since 1.3.0 */
    default double attribute(Attribute attribute) {
        return 0;
    }

    /** Before anything changes it. @since 1.3.0 */
    default double baseAttribute(Attribute attribute) {
        return 0;
    }

    /** With everything that changes it but what it wears or holds: the game takes a moment to add that. @since 1.3.0 */
    default double bareAttribute(Attribute attribute) {
        return 0;
    }

    /**
     * Changes an attribute without touching its base, saved with the entity. The same id replaces the previous one.
     *
     * @param id     for example "mymod:strong"
     * @param times  true to multiply everything by 1 + amount, false to add it
     * @param amount 0 removes it
     * @since 1.3.0
     */
    default void modify(Attribute attribute, String id, boolean times, double amount) {
    }

    /** What it carries there. Never null. @since 1.3.0 */
    default ItemRef gear(GearSlot slot) {
        return ItemRef.of("minecraft:air", 1);
    }

    /**
     * Only for mobs, not for players.
     *
     * @param chance from 0 to 1, that it falls when a player kills it. It falls worn out, as the game does.
     * @since 1.3.0
     */
    default void setGear(GearSlot slot, ItemRef stack, float chance) {
    }

    /** @since 1.3.0 */
    default Arms arms() {
        return Arms.NONE;
    }

    /** If it is seen with the armor on. Illagers can wear it, but it does not show. @since 1.3.0 */
    default boolean showsArmor() {
        return false;
    }

    /** It only attacks who provokes it: endermen, bees, zombified piglins. @since 1.3.0 */
    default boolean isNeutral() {
        return false;
    }

    /** If its type is in a tag, such as "minecraft:skeletons". In 1.12.2 there are no tags: always false. @since 1.3.0 */
    default boolean isIn(String tag) {
        return false;
    }

    /**
     * @param ticks     -1 so that it never ends
     * @param level     0 is level I
     * @param particles false for none
     * @return false if it cannot have it
     * @since 1.3.0
     */
    default boolean addEffect(String id, int ticks, int level, boolean particles) {
        return false;
    }

    /** Whom it attacks from now on. Null for nobody. @since 1.3.0 */
    default void setTarget(EntityRef target) {
    }

    /** A player who is sleeping gets up. @since 1.3.0 */
    default void wake() {
    }

    /** Disappears without dying: no drops. */
    void remove();

    /** The native entity. */
    Object raw();
}