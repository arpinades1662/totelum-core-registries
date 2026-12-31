package totelumarpinades.registries.impl;

//? if >=1.12 {
import net.minecraft.client.util.ITooltipFlag;
//?}
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
//? if >=1.12.2 {
import net.minecraftforge.common.IRarity;
//?} else {
/*import net.minecraft.item.EnumRarity;
*///?}
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import totelumarpinades.registries.api.ItemSpec;

import java.util.List;

/** Food has its own base class in 1.12.2. */
final class ModFood extends ItemFood {
    private final ItemSpec spec;

    ModFood(ItemSpec spec) {
        super(spec.nutrition(), spec.saturation(), false);
        this.spec = spec;
        if (spec.isAlwaysEdible()) setAlwaysEdible();
    }

    @Override
    //? if >=1.11 {
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        return spec.use() == null ? super.onItemRightClick(world, player, hand) : Acts.use(spec, world, player, hand);
    //?} else if >=1.9 {
    /*public ActionResult<ItemStack> onItemRightClick(ItemStack stack, World world, EntityPlayer player, EnumHand hand) {
        return spec.use() == null ? super.onItemRightClick(stack, world, player, hand) : Acts.use(spec, world, player, hand);
    *///?} else {
    /*public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        return spec.use() == null ? super.onItemRightClick(stack, world, player) : Acts.use(spec, world, player, EnumHand.MAIN_HAND).getResult();
    *///?}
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

    //? if >=1.8 {
    @Override
    public boolean shouldCauseReequipAnimation(ItemStack before, ItemStack now, boolean slotChanged) {
        return !Acts.steady(before, now, slotChanged) && super.shouldCauseReequipAnimation(before, now, slotChanged);
    }
    //?}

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
