//? if <1.9 {
package totelumarpinades.registries.old;

import net.minecraft.entity.EntityLiving;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.pathfinding.PathNodeType;

public final class OnEntityLiving {
    private OnEntityLiving() {
    }

    public static EntityEquipmentSlot getSlotForItemStack(ItemStack stack) {
        int at = stack == null || stack.getItem() == null ? 0 : EntityLiving.getArmorPosition(stack);
        for (EntityEquipmentSlot s : EntityEquipmentSlot.values()) if (s.getSlotIndex() == at) return s;
        return EntityEquipmentSlot.MAINHAND;
    }

    public static void setDropChance(EntityLiving e, EntityEquipmentSlot at, float chance) {
        if (at != EntityEquipmentSlot.OFFHAND) e.setEquipmentDropChance(at.getSlotIndex(), chance);
    }

    //? if >=1.8 <1.8.8 {
    /** Where the game keeps whether it thinks. */
    private static final int NO_AI = 15;

    public static boolean isAIDisabled(EntityLiving e) {
        return e.getDataWatcher().getWatchableObjectByte(NO_AI) != 0;
    }

    public static void setNoAI(EntityLiving e, boolean value) {
        e.getDataWatcher().updateObject(NO_AI, (byte) (value ? 1 : 0));
    }
    //?}

    public static float getPathPriority(EntityLiving e, PathNodeType type) {
        return type.getPriority();
    }
}
//?}
