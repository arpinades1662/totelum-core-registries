package totelumarpinades.registries.impl;

import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.world.World;
import net.minecraftforge.common.IRarity;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import totelumarpinades.registries.api.ItemSpec;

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
    public IRarity getForgeRarity(ItemStack stack) {
        return EnumRarity.valueOf(spec.rarity().name());
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, World world, List<String> lines, ITooltipFlag flag) {
        for (String key : spec.tooltip()) lines.add("\u00a77" + I18n.format(key));
    }
}