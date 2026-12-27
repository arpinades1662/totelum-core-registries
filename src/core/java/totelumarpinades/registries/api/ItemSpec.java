package totelumarpinades.registries.api;

import totelumarpinades.registries.internal.Bridge;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Predicate;

/** Describes an item. Finish with {@link #register()}. */
public final class ItemSpec {
    /** Rarity, which sets the color of the name. */
    public enum Rarity { COMMON, UNCOMMON, RARE, EPIC }

    /** Reacts to a right click. Runs on the server only. */
    @FunctionalInterface
    public interface Use {
        /** Returns true if the click did something. */
        boolean use(PlayerRef player);
    }

    /** Reacts to a right click on a living entity. Runs on the server only and only with the main hand. */
    @FunctionalInterface
    public interface UseEntity {
        /** Returns true if the click did something. Read the item with {@link PlayerRef#mainHand()}. */
        boolean use(PlayerRef player, EntityRef target);
    }

    /** Reacts to a right click on a block. Runs on the server only and only with the main hand. */
    @FunctionalInterface
    public interface UseBlock {
        /**
         * @param block the block clicked
         * @param next  the position in front of the clicked side
         */
        boolean use(PlayerRef player, BlockRef block, BlockRef next);
    }

    private final ModContext mod;
    private final String name;
    private int stackSize = 64;
    private int durability;
    private Rarity rarity = Rarity.COMMON;
    private boolean fireproof;
    private int nutrition;
    private float saturation;
    private boolean alwaysEdible;
    private String tab;
    private Use use;
    private UseEntity useEntity;
    private UseBlock useBlock;
    private BiConsumer<ItemRef, Consumer<String>> info;
    private Predicate<ItemRef> glint;
    private WearSlot wearSlot;
    private int protection;
    private String wearSound;
    private String repair;
    private final List<String> tooltip = new ArrayList<>();

    ItemSpec(ModContext mod, String name) {
        this.mod = mod;
        this.name = name;
    }

    public ItemSpec stackSize(int size) {
        if (size < 1 || size > 64) throw new IllegalArgumentException("Stack size must be 1-64: " + size);
        this.stackSize = size;
        return this;
    }

    /** Makes the item damageable; it stops stacking. */
    public ItemSpec durability(int uses) {
        if (uses < 1) throw new IllegalArgumentException("Durability must be positive: " + uses);
        this.durability = uses;
        this.stackSize = 1;
        return this;
    }

    public ItemSpec rarity(Rarity rarity) {
        this.rarity = rarity;
        return this;
    }

    /** Survives fire and lava. In 1.12.2, explosions too. */
    public ItemSpec fireproof() {
        this.fireproof = true;
        return this;
    }

    public ItemSpec food(int nutrition, float saturation) {
        this.nutrition = nutrition;
        this.saturation = saturation;
        return this;
    }

    public ItemSpec alwaysEdible() {
        this.alwaysEdible = true;
        return this;
    }

    /**
     * Makes it something to wear; it stops stacking. A right click puts it on, so it cannot do anything else. With
     * {@link #durability}, hits wear it out. How it looks on the body is up to
     * {@link totelumarpinades.registries.api.client.Client#wear}. From 1.20.5 on, the game only enchants what is in the item tags
     * of its slot: minecraft:head_armor, chest_armor, leg_armor and foot_armor.
     *
     * @param protection armor points: a full set of leather gives 7, and one of iron, 15
     * @param sound      when it is put on, for example "minecraft:item.armor.equip_leather"
     * @since 1.2.0
     */
    public ItemSpec wear(WearSlot slot, int protection, String sound) {
        this.wearSlot = slot;
        this.protection = protection;
        this.wearSound = sound;
        this.stackSize = 1;
        return this;
    }

    /** The item that repairs it in an anvil. Only for what is worn; if it is from your mod, register it before. @since 1.2.0 */
    public ItemSpec repairedWith(String itemId) {
        this.repair = itemId;
        return this;
    }

    /** Name of a tab of this same mod, created with {@link ModContext#tab(String)}. */
    public ItemSpec tab(String tab) {
        this.tab = tab;
        return this;
    }

    /** Adds a translated line under the name. */
    public ItemSpec tooltip(String translationKey) {
        this.tooltip.add(translationKey);
        return this;
    }

    public ItemSpec onUse(Use use) {
        this.use = use;
        return this;
    }

    /** @since 1.1.0 */
    public ItemSpec onUseEntity(UseEntity use) {
        this.useEntity = use;
        return this;
    }

    /** @since 1.1.0 */
    public ItemSpec onUseBlock(UseBlock use) {
        this.useBlock = use;
        return this;
    }

    /** Lines that depend on the stack, already translated. Runs on the client only. @since 1.1.0 */
    public ItemSpec info(BiConsumer<ItemRef, Consumer<String>> lines) {
        this.info = lines;
        return this;
    }

    /** When to shine as if enchanted. @since 1.1.0 */
    public ItemSpec glint(Predicate<ItemRef> when) {
        this.glint = when;
        return this;
    }

    public Entry<Object> register() {
        if ((durability > 0 || wearSlot != null) && stackSize != 1) throw new IllegalStateException(name + ": what wears out or is worn cannot stack");
        if (wearSlot != null && (use != null || useEntity != null || useBlock != null || nutrition > 0)) {
            throw new IllegalStateException(name + ": a right click puts it on, so it cannot be used or eaten");
        }
        Entry<Object> entry = mod.register(RegistryIds.ITEM, name, () -> Bridge.get().createItem(this));
        if (tab != null) TabSpec.add(mod.id(), tab, entry);
        return entry;
    }

    public String modId() { return mod.id(); }
    public String name() { return name; }
    public int stackSize() { return stackSize; }
    public int durability() { return durability; }
    public Rarity rarity() { return rarity; }
    public boolean isFireproof() { return fireproof; }
    public int nutrition() { return nutrition; }
    public float saturation() { return saturation; }
    public boolean isAlwaysEdible() { return alwaysEdible; }
    public String tab() { return tab; }
    public Use use() { return use; }
    public UseEntity useEntity() { return useEntity; }
    public UseBlock useBlock() { return useBlock; }
    public BiConsumer<ItemRef, Consumer<String>> info() { return info; }
    public Predicate<ItemRef> glint() { return glint; }
    /** Null if it is not worn. */
    public WearSlot wearSlot() { return wearSlot; }
    public int protection() { return protection; }
    public String wearSound() { return wearSound; }
    /** Null if nothing repairs it. */
    public String repair() { return repair; }
    public List<String> tooltip() { return Collections.unmodifiableList(tooltip); }
}