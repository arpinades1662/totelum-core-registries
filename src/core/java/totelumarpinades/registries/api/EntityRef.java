package totelumarpinades.registries.api;

import java.util.Set;
import java.util.UUID;

/**
 * An entity, the same in every version. What only living things have does nothing on the others.
 *
 * @since 1.1.0
 */
public interface EntityRef {
    enum Attribute { MAX_HEALTH, ATTACK_DAMAGE, MOVEMENT_SPEED, ARMOR, KNOCKBACK_RESISTANCE }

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

    /** Null if it is not a player. */
    PlayerRef asPlayer();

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

    /** @param attacker may be null. Returns false if it did not take any damage. */
    boolean hurt(EntityRef attacker, Damage kind, float amount);

    void setOnFire(int seconds);

    /** @param level 0 is level I */
    void addEffect(String id, int ticks, int level);

    /** Disappears without dying: no drops. */
    void remove();

    /** The native entity. */
    Object raw();
}