package totelumarpinades.registries.api;

/** A block at a position. */
public final class BlockRef {
    private final String dimension;
    private final int x;
    private final int y;
    private final int z;
    private final String blockId;

    public BlockRef(String dimension, int x, int y, int z, String blockId) {
        this.dimension = dimension;
        this.x = x;
        this.y = y;
        this.z = z;
        this.blockId = blockId;
    }

    /** For example "minecraft:overworld". */
    public String dimension() { return dimension; }
    public int x() { return x; }
    public int y() { return y; }
    public int z() { return z; }
    /** For example "minecraft:stone". */
    public String blockId() { return blockId; }

    @Override
    public String toString() {
        return blockId + " @ " + dimension + " " + x + " " + y + " " + z;
    }
}