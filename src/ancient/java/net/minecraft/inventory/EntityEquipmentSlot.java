//? if <1.9 {
package net.minecraft.inventory;

public enum EntityEquipmentSlot {
    MAINHAND(Type.HAND, 0, 0), OFFHAND(Type.HAND, 1, 5), FEET(Type.ARMOR, 0, 1), LEGS(Type.ARMOR, 1, 2), CHEST(Type.ARMOR, 2, 3), HEAD(Type.ARMOR, 3, 4);

    public enum Type {
        HAND, ARMOR
    }

    private final Type type;
    private final int index;
    private final int slot;

    EntityEquipmentSlot(Type type, int index, int slot) {
        this.type = type;
        this.index = index;
        this.slot = slot;
    }

    public Type getSlotType() {
        return type;
    }

    public int getIndex() {
        return index;
    }

    /** The number that the older versions give it; that of the left hand does not exist. */
    public int getSlotIndex() {
        return slot;
    }

    public String getName() {
        return name().toLowerCase(java.util.Locale.ROOT);
    }
}
//?}
