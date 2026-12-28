package totelumarpinades.registries.api;

import java.io.File;
import java.util.List;

/**
 * A dimension, the same in every version.
 *
 * @since 1.1.0
 */
public interface WorldRef {
    /** For example "minecraft:overworld". */
    String dimension();

    boolean isClient();

    /** Null if there is none. */
    EntityRef entity(int id);

    List<EntityRef> entities(double minX, double minY, double minZ, double maxX, double maxY, double maxZ);

    /** Server only. Null if the game does not have that type or refuses to add it. */
    EntityRef spawn(String type, double x, double y, double z, float yaw);

    /** True if a body of this size fits there without touching blocks. */
    boolean isFree(double minX, double minY, double minZ, double maxX, double maxY, double maxZ);

    boolean isDay();

    boolean seesSky(double x, double y, double z);

    /** First solid block in a straight line, or null. */
    BlockHit trace(EntityRef who, double fromX, double fromY, double fromZ, double toX, double toY, double toZ);

    /** Server only: every player near hears it. The range grows with volumes over 1: 16 blocks each. */
    void sound(String id, double x, double y, double z, float volume, float pitch);

    /**
     * Server only. Names of the current version, such as "minecraft:smoke". Those made of a block carry it after a space:
     * "minecraft:falling_dust minecraft:sand". Unknown ones are ignored.
     */
    void particles(String id, double x, double y, double z, int count, double spread, double speed);

    /** Server only. */
    void drop(ItemRef stack, double x, double y, double z);

    /** Server only. */
    void experience(double x, double y, double z, int amount);

    /** For example "minecraft:plains". @since 1.2.0 */
    String biome(double x, double y, double z);

    /** From 0, dark, to 15. Counts the hour and the storms, so it only works on the server. @since 1.2.0 */
    int light(double x, double y, double z);

    /** @since 1.2.0 */
    boolean isRaining();

    /** @since 1.2.0 */
    boolean isThundering();

    /** Ticks of the day: 0 is dawn, 6000 noon, 12000 dusk and 18000 midnight. @since 1.2.0 */
    int hour();

    /** Ticks since the world began, also those skipped by sleeping. @since 1.2.0 */
    long time();

    /** @since 1.2.0 */
    boolean isWater(double x, double y, double z);

    /** The difficulty in which nothing hurts the players. @since 1.2.0 */
    boolean isPeaceful();

    /** Asking about other places would load them: check this first. @since 1.2.0 */
    boolean isLoaded(double x, double z);

    /**
     * Height of the first floor under a point, as something that walks would feel it: slabs, stairs, snow.
     *
     * @param down how far to look, in blocks
     * @return NaN if there is none so near, or if the point is inside a block
     * @since 1.2.0
     */
    double floor(double x, double y, double z, double down);

    /** Height of the first free block over the highest one that stops a body, leaves apart. Water counts. @since 1.2.0 */
    int surface(double x, double z);

    /** The same with the leaves: what something that flies has to clear. @since 1.2.0 */
    default int canopy(double x, double z) {
        return surface(x, z);
    }

    /** @since 1.2.0 */
    BlockRef block(double x, double y, double z);

    /**
     * Server only: a creature puts a block there, if the "mobGriefing" rule lets it.
     *
     * @param id with its state if it needs one, such as "minecraft:oak_log[axis=x]"
     * @return false if it could not
     * @since 1.2.0
     */
    default boolean setBlock(double x, double y, double z, String id) {
        return false;
    }

    /**
     * Server only: a creature breaks the block there, if the "mobGriefing" rule lets it.
     *
     * @param drops if it leaves what it gives
     * @return false if it could not
     * @since 1.2.0
     */
    default boolean breakBlock(double x, double y, double z, boolean drops) {
        return false;
    }

    /** @since 1.2.0 */
    List<PlayerRef> players();

    /** Server only: where this world is saved. All its dimensions share it. @since 1.2.0 */
    File folder();

    // Since 1.3.0.

    /**
     * Server only: puts a mob as the game would, with the gear that it brings, if it fits there. A piglin does not turn into a
     * zombie out of the Nether. It does not look at the light or at the ground.
     *
     * @return null if it does not fit
     * @since 1.3.0
     */
    default EntityRef spawnReady(String type, double x, double y, double z, float yaw) {
        return null;
    }

    /**
     * Server only: the game tries to make monsters appear there, those of that place and with all its rules, except the one
     * about how many there can be. Most times nothing comes out.
     *
     * @return those that have appeared
     * @since 1.3.0
     */
    default List<EntityRef> spawnNaturally(double x, double y, double z) {
        return java.util.Collections.emptyList();
    }

    /** Server only: monsters that the game counts in this dimension. @since 1.3.0 */
    default int monsters() {
        return 0;
    }

    /** Server only: how many have to be there for the game to stop making more. @since 1.3.0 */
    default int monsterLimit() {
        return 0;
    }

    /** Server only: whether the game rules let monsters appear on their own. @since 1.3.0 */
    default boolean spawnsMobs() {
        return true;
    }

    /** The native world. */
    Object raw();

    /** Where a line met a block. */
    final class BlockHit {
        public final BlockRef block;
        public final double x;
        public final double y;
        public final double z;
        /** Direction the face looks at. */
        public final int sideX;
        public final int sideY;
        public final int sideZ;

        public BlockHit(BlockRef block, double x, double y, double z, int sideX, int sideY, int sideZ) {
            this.block = block;
            this.x = x;
            this.y = y;
            this.z = z;
            this.sideX = sideX;
            this.sideY = sideY;
            this.sideZ = sideZ;
        }
    }
}