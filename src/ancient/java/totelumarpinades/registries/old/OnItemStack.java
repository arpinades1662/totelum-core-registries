//? if <1.11 {
package totelumarpinades.registries.old;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
/*? if <1.9 {*/import net.minecraft.item.ItemArmor;/*?}*/
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

// Until 1.11 an empty stack is null.
public final class OnItemStack {
    // What nothing is made of.
    private static final Item AIR = new Item();

    /*? if <1.9 {*/private static final java.util.UUID PROTECTION = java.util.UUID.fromString("2AD3F246-FEE1-4E67-B886-69FD380BB150");/*?}*/

    private OnItemStack() {
    }

    public static ItemStack EMPTY() {
        return null;
    }

    public static boolean isEmpty(ItemStack s) {
        return s == null || s.stackSize <= 0 || s.getItem() == null;
    }

    public static int getCount(ItemStack s) {
        return isEmpty(s) ? 0 : s.stackSize;
    }

    public static void setCount(ItemStack s, int count) {
        if (s != null) s.stackSize = Math.max(0, count);
    }

    public static void shrink(ItemStack s, int by) {
        if (s != null) s.stackSize = Math.max(0, s.stackSize - by);
    }

    public static void grow(ItemStack s, int by) {
        shrink(s, -by);
    }

    public static Item getItem(ItemStack s) {
        Item item = s == null ? null : s.getItem();
        return item == null ? AIR : item;
    }

    public static ItemStack copy(ItemStack s) {
        return s == null || s.getItem() == null ? null : s.copy();
    }

    public static ItemStack splitStack(ItemStack s, int amount) {
        if (isEmpty(s)) return null;
        return s.splitStack(Math.min(amount, s.stackSize));
    }

    public static boolean hasTagCompound(ItemStack s) {
        return s != null && s.hasTagCompound();
    }

    public static NBTTagCompound getTagCompound(ItemStack s) {
        return s == null ? null : s.getTagCompound();
    }

    public static void setTagCompound(ItemStack s, NBTTagCompound tag) {
        if (s != null) s.setTagCompound(tag);
    }

    public static int getMetadata(ItemStack s) {
        return s == null ? 0 : s.getItemDamage();
    }

    public static int getItemDamage(ItemStack s) {
        return s == null ? 0 : s.getItemDamage();
    }

    public static int getMaxStackSize(ItemStack s) {
        return s == null || s.getItem() == null ? 64 : s.getMaxStackSize();
    }

    public static boolean isItemEnchanted(ItemStack s) {
        return s != null && s.isItemEnchanted();
    }

    public static boolean isItemDamaged(ItemStack s) {
        return s != null && s.isItemDamaged();
    }

    public static boolean isItemStackDamageable(ItemStack s) {
        return s != null && s.isItemStackDamageable();
    }

    public static boolean getHasSubtypes(ItemStack s) {
        return s != null && s.getItem() != null && s.getHasSubtypes();
    }

    public static void damageItem(ItemStack s, int uses, EntityLivingBase who) {
        if (s != null) s.damageItem(uses, who);
    }

    public static String getDisplayName(ItemStack s) {
        return s == null || s.getItem() == null ? "" : s.getDisplayName();
    }

    public static ItemStack make(NBTTagCompound tag) {
        return ItemStack.loadItemStackFromNBT(tag);
    }

    public static int getMaxDamage(ItemStack s) {
        return s == null || s.getItem() == null ? 0 : s.getMaxDamage();
    }

    public static EnumRarity getRarity(ItemStack s) {
        return s == null || s.getItem() == null ? EnumRarity.COMMON : s.getRarity();
    }

    public static Multimap<String, AttributeModifier> getAttributeModifiers(ItemStack s, EntityEquipmentSlot at) {
        //? if >=1.9 {
        return s == null || s.getItem() == null ? HashMultimap.create() : s.getAttributeModifiers(at);
        //?} else {
        Multimap<String, AttributeModifier> all = HashMultimap.create();
        if (s == null || s.getItem() == null || OnEntityLiving.getSlotForItemStack(s) != at) return all;
        all.putAll(s.getAttributeModifiers());
        // The armor was not an attribute yet.
        if (s.getItem() instanceof ItemArmor) all.put("generic.armor", new AttributeModifier(PROTECTION, "Armor modifier", ((ItemArmor) s.getItem()).damageReduceAmount, 0));
        return all;
        //?}
    }

    @SideOnly(Side.CLIENT)
    public static boolean hasEffect(ItemStack s) {
        return s != null && s.getItem() != null && s.hasEffect();
    }
}
//?}
