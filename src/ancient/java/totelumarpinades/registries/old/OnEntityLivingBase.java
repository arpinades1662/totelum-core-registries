//? if <1.9 {
package totelumarpinades.registries.old;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumHandSide;
import java.util.ArrayList;
import java.util.List;

public final class OnEntityLivingBase {
    private OnEntityLivingBase() {
    }

    //? if <1.8 {
    // Only the clients had it.
    public static void setRotationYawHead(EntityLivingBase e, float yaw) {
        e.rotationYawHead = yaw;
    }
    //?}

    // Until 1.9 nobody has anything in the left hand.
    public static ItemStack getHeldItemMainhand(EntityLivingBase e) {
        return e.getHeldItem();
    }

    public static ItemStack getHeldItemOffhand(EntityLivingBase e) {
        return null;
    }

    public static ItemStack getHeldItem(EntityLivingBase e, EnumHand hand) {
        return hand == EnumHand.MAIN_HAND ? e.getHeldItem() : null;
    }

    public static void setHeldItem(EntityLivingBase e, EnumHand hand, ItemStack stack) {
        setItemStackToSlot(e, hand == EnumHand.MAIN_HAND ? EntityEquipmentSlot.MAINHAND : EntityEquipmentSlot.OFFHAND, stack);
    }

    public static ItemStack getItemStackFromSlot(EntityLivingBase e, EntityEquipmentSlot at) {
        return at == EntityEquipmentSlot.OFFHAND ? null : e.getEquipmentInSlot(at.getSlotIndex());
    }

    public static void setItemStackToSlot(EntityLivingBase e, EntityEquipmentSlot at, ItemStack stack) {
        if (at == EntityEquipmentSlot.OFFHAND) return;
        if (!(e instanceof EntityPlayer)) {
            e.setCurrentItemOrArmor(at.getSlotIndex(), stack);
            return;
        }
        // For a player the game counts the places in another way.
        EntityPlayer p = (EntityPlayer) e;
        if (at == EntityEquipmentSlot.MAINHAND) p.inventory.setInventorySlotContents(p.inventory.currentItem, stack);
        else p.inventory.armorInventory[at.getIndex()] = stack;
    }

    public static Iterable<ItemStack> getEquipmentAndArmor(EntityLivingBase e) {
        List<ItemStack> all = new ArrayList<>();
        for (int i = 0; i < 5; i++) all.add(e.getEquipmentInSlot(i));
        return all;
    }

    public static EnumHandSide getPrimaryHand(EntityLivingBase e) {
        return EnumHandSide.RIGHT;
    }

    public static boolean isHandActive(EntityLivingBase e) {
        return e instanceof EntityPlayer && ((EntityPlayer) e).isUsingItem();
    }

    public static ItemStack getActiveItemStack(EntityLivingBase e) {
        return isHandActive(e) ? e.getHeldItem() : null;
    }
}
//?}
