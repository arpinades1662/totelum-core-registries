package totelumarpinades.registries.api;

import totelumarpinades.registries.internal.Bridge;

/** Describes a block. Finish with {@link #register()}. */
public final class BlockSpec {
    /** Look, sound and, in old versions, material of the block. */
    public enum Kind { STONE, METAL, WOOD, DIRT, SAND, GLASS, WOOL, PLANT }

    /** Reacts to a right click. Runs on the server only. */
    @FunctionalInterface
    public interface Use {
        /** Returns true if the click did something. */
        boolean use(PlayerRef player, BlockRef block);
    }

    private final ModContext mod;
    private final String name;
    private Kind kind = Kind.STONE;
    private float hardness = 1.5F;
    private float resistance = 6F;
    private int light;
    private float slipperiness = 0.6F;
    private boolean needsTool;
    private boolean noCollision;
    private boolean transparent;
    private boolean dropsSelf = true;
    private boolean withItem = true;
    private String tab;
    private Use use;

    BlockSpec(ModContext mod, String name) {
        this.mod = mod;
        this.name = name;
    }

    public BlockSpec kind(Kind kind) {
        this.kind = kind;
        return this;
    }

    /** A hardness of -1 makes it unbreakable. */
    public BlockSpec strength(float hardness, float resistance) {
        this.hardness = hardness;
        this.resistance = resistance;
        return this;
    }

    public BlockSpec light(int level) {
        if (level < 0 || level > 15) throw new IllegalArgumentException("Light must be 0-15: " + level);
        this.light = level;
        return this;
    }

    /** 0.6 is normal ground and 0.98 is ice. */
    public BlockSpec slipperiness(float value) {
        this.slipperiness = value;
        return this;
    }

    /** Only drops with the right tool. From 1.17 the tool is chosen with the mineable/* tags. */
    public BlockSpec needsTool() {
        this.needsTool = true;
        return this;
    }

    public BlockSpec noCollision() {
        this.noCollision = true;
        return this;
    }

    /** For glass-like or irregular models: does not hide the faces of its neighbors. */
    public BlockSpec transparent() {
        this.transparent = true;
        return this;
    }

    /** By default a block without loot table drops itself; this turns that off. */
    public BlockSpec noDrops() {
        this.dropsSelf = false;
        return this;
    }

    public BlockSpec withoutItem() {
        this.withItem = false;
        return this;
    }

    /** Name of a tab of this same mod, created with {@link ModContext#tab(String)}. */
    public BlockSpec tab(String tab) {
        this.tab = tab;
        return this;
    }

    public BlockSpec onUse(Use use) {
        this.use = use;
        return this;
    }

    public Entry<Object> register() {
        if (tab != null && !withItem) throw new IllegalStateException(name + ": a block without item cannot be in a tab");
        Entry<Object> block = mod.register(RegistryIds.BLOCK, name, () -> Bridge.get().createBlock(this));
        if (withItem) {
            Entry<Object> item = mod.register(RegistryIds.ITEM, name, () -> Bridge.get().createBlockItem(this, block.get()));
            if (tab != null) TabSpec.add(mod.id(), tab, item);
        }
        return block;
    }

    public String modId() { return mod.id(); }
    public String name() { return name; }
    public Kind kind() { return kind; }
    public float hardness() { return hardness; }
    public float resistance() { return resistance; }
    public int light() { return light; }
    public float slipperiness() { return slipperiness; }
    public boolean isToolNeeded() { return needsTool; }
    public boolean hasCollision() { return !noCollision; }
    public boolean isTransparent() { return transparent; }
    public boolean isDroppingSelf() { return dropsSelf; }
    public String tab() { return tab; }
    public Use use() { return use; }
}