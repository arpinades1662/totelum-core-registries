package totelumarpinades.registries.impl;

import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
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
import totelumarpinades.registries.api.client.Client;

import java.util.List;

final class ModItem extends Item {
    private final ItemSpec spec;

    ModItem(ItemSpec spec) {
        this.spec = spec;
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        if (spec.use() == null) return super.onItemRightClick(world, player, hand);
        boolean done = world.isRemote || spec.use().use(new PlayerImpl(player));
        return new ActionResult<>(done ? EnumActionResult.SUCCESS : EnumActionResult.PASS, player.getHeldItem(hand));
    }

    @Override
    public boolean itemInteractionForEntity(ItemStack stack, EntityPlayer player, EntityLivingBase target, EnumHand hand) {
        if (spec.useEntity() == null || hand != EnumHand.MAIN_HAND) return false;
        return player.world.isRemote || spec.useEntity().use(new PlayerImpl(player), new EntityImpl(target));
    }

    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand, EnumFacing side, float x, float y, float z) {
        if (spec.useBlock() == null || hand != EnumHand.MAIN_HAND) return EnumActionResult.PASS;
        if (world.isRemote) return EnumActionResult.SUCCESS;
        BlockPos next = pos.offset(side);
        boolean done = spec.useBlock().use(new PlayerImpl(player), Hooks.ref(world, pos, world.getBlockState(pos)), Hooks.ref(world, next, world.getBlockState(next)));
        return done ? EnumActionResult.SUCCESS : EnumActionResult.PASS;
    }

    /** There are no fireproof items yet in 1.12.2: the void still destroys it. */
    @Override
    public boolean onEntityItemUpdate(EntityItem dropped) {
        if (spec.isFireproof()) dropped.setEntityInvulnerable(true);
        return false;
    }

    /** With the items that handle the mouse, new data does not lower the hand. */
    @Override
    public boolean shouldCauseReequipAnimation(ItemStack before, ItemStack now, boolean slotChanged) {
        if (!slotChanged && before.getItem() == now.getItem() && Client.controlOf(new ItemImpl(now)) != null) return false;
        return super.shouldCauseReequipAnimation(before, now, slotChanged);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean hasEffect(ItemStack stack) {
        return spec.glint() != null && spec.glint().test(new ItemImpl(stack)) || super.hasEffect(stack);
    }

    @Override
    public IRarity getForgeRarity(ItemStack stack) {
        return EnumRarity.valueOf(spec.rarity().name());
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, World world, List<String> lines, ITooltipFlag flag) {
        for (String key : spec.tooltip()) lines.add("\u00a77" + I18n.format(key));
        if (spec.info() != null) spec.info().accept(new ItemImpl(stack), line -> lines.add("\u00a77" + line));
    }
}