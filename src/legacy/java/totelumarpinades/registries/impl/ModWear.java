package totelumarpinades.registries.impl;

import net.minecraft.client.model.ModelBiped;
//? if >=1.12 {
import net.minecraft.client.util.ITooltipFlag;
//?}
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
//? if >=1.12.2 {
import net.minecraftforge.common.IRarity;
//?} else {
/*import net.minecraft.item.EnumRarity;
*///?}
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
        super(material(spec, "", SoundEvents.ITEM_ARMOR_EQUIP_LEATHER), 0, /*? if >=1.9 {*/slot(spec)/*?} else {*//*3 - slot(spec).getIndex()*//*?}*/);
        this.spec = spec;
        // The game puts it in the tab of combat; the mod says where it goes.
        setCreativeTab(null);
    }

    private static EntityEquipmentSlot slot(ItemSpec s) {
        return EntityEquipmentSlot.valueOf(s.wearSlot().name());
    }

    private static ArmorMaterial material(ItemSpec s, String suffix, SoundEvent sound) {
        String name = s.modId() + ":" + s.name() + suffix;
        int p = s.protection();
        return EnumHelper.addArmorMaterial(name, /*? if >=1.8 {*/name, /*?}*/0, new int[]{p, p, p, p}, ENCHANTMENT/*? if >=1.9 {*/, sound/*?}*//*? if >=1.9.4 {*/, 0/*?}*/);
    }

    //? if >=1.9 {
    @Override
    public ArmorMaterial getArmorMaterial() {
        if (heard == null && spec != null) {
            SoundEvent sound = OldNames.sound(spec.wearSound());
            if (sound != null) heard = material(spec, ":heard", sound);
        }
        return heard == null ? super.getArmorMaterial() : heard;
    }
    //?}

    @Override
    public boolean getIsRepairable(ItemStack worn, ItemStack with) {
        return spec.repair() != null && ItemImpl.idOf(with).equals(spec.repair());
    }

    @Override
    @SideOnly(Side.CLIENT)
    public ModelBiped getArmorModel(EntityLivingBase who, ItemStack stack, /*? if >=1.9 {*/EntityEquipmentSlot/*?} else {*//*int*//*?}*/ slot/*? if >=1.8.9 {*/, ModelBiped usual/*?}*/) {
        return Wearing.model(stack);
    }

    /** The game binds one before every armor, although this one brings its own later: any that exists. */
    @Override
    public String getArmorTexture(ItemStack stack, Entity who, /*? if >=1.9 {*/EntityEquipmentSlot/*?} else {*//*int*//*?}*/ slot, String type) {
        return "minecraft:textures/models/armor/leather_layer_1.png";
    }

    /** The game would put the whole stack on. */
    @Override
    //? if >=1.11 {
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        return putOn(world, player, hand);
    //?} else if >=1.9 {
    /*public ActionResult<ItemStack> onItemRightClick(ItemStack stack, World world, EntityPlayer player, EnumHand hand) {
        return putOn(world, player, hand);
    *///?} else {
    /*public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        return putOn(world, player, EnumHand.MAIN_HAND).getResult();
    *///?}
    }

    private ActionResult<ItemStack> putOn(World world, EntityPlayer player, EnumHand hand) {
        if (spec.use() != null) return Acts.use(spec, world, player, hand);
        ItemStack held = player.getHeldItem(hand);
        if (!player.getItemStackFromSlot(slot(spec)).isEmpty()) return new ActionResult<>(EnumActionResult.FAIL, held);
        player.setItemStackToSlot(slot(spec), held.splitStack(1));
        // Until 1.9 the game puts it on in silence.
        /*? if <1.9 {*//*SoundEvent sound = OldNames.sound(spec.wearSound()); if (sound != null) world.playSound(null, player.posX, player.posY, player.posZ, sound, null, 1, 1);*//*?}*/
        return new ActionResult<>(EnumActionResult.SUCCESS, held);
    }

    @Override
    //? if >=1.9 {
    public boolean itemInteractionForEntity(ItemStack stack, EntityPlayer player, EntityLivingBase target, EnumHand hand) {
        return Acts.onEntity(spec, player, target, hand);
    //?} else {
    /*public boolean itemInteractionForEntity(ItemStack stack, EntityPlayer player, EntityLivingBase target) {
        return Acts.onEntity(spec, player, target, EnumHand.MAIN_HAND);
    *///?}
    }

    @Override
    //? if >=1.11 {
    public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand, EnumFacing side, float x, float y, float z) {
        return Acts.onBlock(spec, player, world, pos, hand, side);
    //?} else if >=1.9 {
    /*public EnumActionResult onItemUse(ItemStack stack, EntityPlayer player, World world, BlockPos pos, EnumHand hand, EnumFacing side, float x, float y, float z) {
        return Acts.onBlock(spec, player, world, pos, hand, side);
    *///?} else if >=1.8 {
    /*public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, BlockPos pos, EnumFacing side, float x, float y, float z) {
        return Acts.onBlock(spec, player, world, pos, EnumHand.MAIN_HAND, side) == EnumActionResult.SUCCESS;
    *///?} else {
    /*public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int bx, int by, int bz, int side, float x, float y, float z) {
        return Acts.onBlock(spec, player, world, new BlockPos(bx, by, bz), EnumHand.MAIN_HAND, EnumFacing.byIndex(side)) == EnumActionResult.SUCCESS;
    *///?}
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
    /*? if >=1.12.2 {*/public IRarity getForgeRarity(ItemStack stack)/*?} else {*//*public EnumRarity getRarity(ItemStack stack)*//*?}*/ {
        return Acts.rarity(spec);
    }

    @Override
    @SideOnly(Side.CLIENT)
    /*? if >=1.12 {*/public void addInformation(ItemStack stack, World world, List<String> lines, ITooltipFlag flag)/*?} else {*//*public void addInformation(ItemStack stack, EntityPlayer player, List<String> lines, boolean advanced)*//*?}*/ {
        Acts.lines(spec, stack, lines);
    }

    //? if <1.8 {
    /*@Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(net.minecraft.client.renderer.texture.IIconRegister to) {
        itemIcon = totelumarpinades.registries.impl.client.Shapes.icon(this, to);
    }
    *///?}
}
