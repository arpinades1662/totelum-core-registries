package totelumarpinades.registries.impl;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.IRarity;
import net.minecraftforge.common.util.EnumHelper;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import totelumarpinades.registries.api.ItemSpec;
import totelumarpinades.registries.impl.client.Wearing;

import java.util.List;

/** Something to wear. The game only draws, wears out and enchants as armor what is an ItemArmor; its look is a mesh of its own. */
final class ModWear extends ItemArmor {
    /** As leather. */
    private static final int ENCHANTMENT = 15;

    private final ItemSpec spec;
    /** The same with its own sound, which may be registered after the item. */
    private ArmorMaterial heard;

    ModWear(ItemSpec spec) {
        super(material(spec, "", SoundEvents.ITEM_ARMOR_EQUIP_LEATHER), 0, EntityEquipmentSlot.valueOf(spec.wearSlot().name()));
        this.spec = spec;
        // The game puts it in the tab of combat; the mod says where it goes.
        setCreativeTab(null);
    }

    private static ArmorMaterial material(ItemSpec s, String suffix, SoundEvent sound) {
        String name = s.modId() + ":" + s.name() + suffix;
        int p = s.protection();
        return EnumHelper.addArmorMaterial(name, name, 0, new int[]{p, p, p, p}, ENCHANTMENT, sound, 0);
    }

    @Override
    public ArmorMaterial getArmorMaterial() {
        if (heard == null && spec != null) {
            SoundEvent sound = OldNames.sound(spec.wearSound());
            if (sound != null) heard = material(spec, ":heard", sound);
        }
        return heard == null ? super.getArmorMaterial() : heard;
    }

    @Override
    public boolean getIsRepairable(ItemStack worn, ItemStack with) {
        return spec.repair() != null && ItemImpl.idOf(with).equals(spec.repair());
    }

    @Override
    @SideOnly(Side.CLIENT)
    public ModelBiped getArmorModel(EntityLivingBase who, ItemStack stack, EntityEquipmentSlot slot, ModelBiped usual) {
        return Wearing.model(stack);
    }

    /** The game binds one before every armor, although this one brings its own later: any that exists. */
    @Override
    public String getArmorTexture(ItemStack stack, Entity who, EntityEquipmentSlot slot, String type) {
        return "minecraft:textures/models/armor/leather_layer_1.png";
    }

    /** The game would put the whole stack on. */
    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        if (spec.use() != null) return Acts.use(spec, world, player, hand);
        ItemStack held = player.getHeldItem(hand);
        if (!player.getItemStackFromSlot(armorType).isEmpty()) return new ActionResult<>(EnumActionResult.FAIL, held);
        player.setItemStackToSlot(armorType, held.splitStack(1));
        return new ActionResult<>(EnumActionResult.SUCCESS, held);
    }

    @Override
    public boolean itemInteractionForEntity(ItemStack stack, EntityPlayer player, EntityLivingBase target, EnumHand hand) {
        return Acts.onEntity(spec, player, target, hand);
    }

    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand, EnumFacing side, float x, float y, float z) {
        return Acts.onBlock(spec, player, world, pos, hand, side);
    }

    @Override
    public boolean onEntityItemUpdate(EntityItem dropped) {
        Acts.dropped(spec, dropped);
        return false;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean hasEffect(ItemStack stack) {
        return Acts.shines(spec, stack) || super.hasEffect(stack);
    }

    @Override
    public IRarity getForgeRarity(ItemStack stack) {
        return Acts.rarity(spec);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, World world, List<String> lines, ITooltipFlag flag) {
        Acts.lines(spec, stack, lines);
    }
}
