package totelumarpinades.registries.impl;

import net.minecraft.client.util.ITooltipFlag;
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
import net.minecraftforge.common.IRarity;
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
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        return spec.use() == null ? super.onItemRightClick(world, player, hand) : Acts.use(spec, world, player, hand);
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
    public boolean shouldCauseReequipAnimation(ItemStack before, ItemStack now, boolean slotChanged) {
        return !Acts.steady(before, now, slotChanged) && super.shouldCauseReequipAnimation(before, now, slotChanged);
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
