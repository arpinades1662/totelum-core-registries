package totelumarpinades.registries.api;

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

    /** Server only. Names of the current version, such as "minecraft:smoke". Unknown ones are ignored. */
    void particles(String id, double x, double y, double z, int count, double spread, double speed);

    /** Server only. */
    void drop(ItemRef stack, double x, double y, double z);

    /** Server only. */
    void experience(double x, double y, double z, int amount);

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