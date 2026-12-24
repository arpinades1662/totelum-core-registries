package totelumarpinades.registries.api;

import totelumarpinades.registries.internal.Bridge;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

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

    /** Survives fire and lava. Ignored in 1.12.2. */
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

    public Entry<Object> register() {
        if (durability > 0 && stackSize != 1) throw new IllegalStateException(name + ": a damageable item cannot stack");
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
    public List<String> tooltip() { return Collections.unmodifiableList(tooltip); }
}