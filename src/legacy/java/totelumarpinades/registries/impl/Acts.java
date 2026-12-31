package totelumarpinades.registries.impl;

import net.minecraft.client.resources.I18n;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import totelumarpinades.registries.api.ItemSpec;
import totelumarpinades.registries.api.client.Client;

import java.util.List;

/** What every item does as its spec says. In 1.12.2 food and armor have classes of their own, so it cannot be in one of them. */
final class Acts {
    private Acts() {
    }

    static ActionResult<ItemStack> use(ItemSpec spec, World world, EntityPlayer player, EnumHand hand) {
        boolean done = world.isRemote || spec.use().use(new PlayerImpl(player));
        return new ActionResult<>(done ? EnumActionResult.SUCCESS : EnumActionResult.PASS, player.getHeldItem(hand));
    }

    static boolean onEntity(ItemSpec spec, EntityPlayer player, EntityLivingBase target, EnumHand hand) {
        if (spec.useEntity() == null || hand != EnumHand.MAIN_HAND) return false;
        return player.world.isRemote || spec.useEntity().use(new PlayerImpl(player), new EntityImpl(target));
    }

    static EnumActionResult onBlock(ItemSpec spec, EntityPlayer player, World world, BlockPos pos, EnumHand hand, EnumFacing side) {
        if (spec.useBlock() == null || hand != EnumHand.MAIN_HAND) return EnumActionResult.PASS;
        if (world.isRemote) return EnumActionResult.SUCCESS;
        BlockPos next = pos.offset(side);
        boolean done = spec.useBlock().use(new PlayerImpl(player), Hooks.ref(world, pos, world.getBlockState(pos)), Hooks.ref(world, next, world.getBlockState(next)));
        return done ? EnumActionResult.SUCCESS : EnumActionResult.PASS;
    }

    /** There are no fireproof items yet in 1.12.2: the void still destroys it. */
    static void dropped(ItemSpec spec, EntityItem item) {
        if (spec.isFireproof()) item.setEntityInvulnerable(true);
    }

    /** With the items that handle the mouse, new data does not lower the hand. */
    static boolean steady(ItemStack before, ItemStack now, boolean slotChanged) {
        return !slotChanged && before.getItem() == now.getItem() && Client.controlOf(new ItemImpl(now)) != null;
    }

    static boolean shines(ItemSpec spec, ItemStack stack) {
        return spec.glint() != null && spec.glint().test(new ItemImpl(stack));
    }

    static EnumRarity rarity(ItemSpec spec) {
        return EnumRarity.valueOf(spec.rarity().name()/*? if <1.8 {*//*.toLowerCase(java.util.Locale.ROOT)*//*?}*/);
    }

    @SideOnly(Side.CLIENT)
    static void lines(ItemSpec spec, ItemStack stack, List<String> out) {
        for (String key : spec.tooltip()) out.add("\u00a77" + I18n.format(key));
        if (spec.info() != null) spec.info().accept(new ItemImpl(stack), line -> out.add("\u00a77" + line));
    }
}
