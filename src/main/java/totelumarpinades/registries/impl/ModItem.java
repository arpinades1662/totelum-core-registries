package totelumarpinades.registries.impl;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import totelumarpinades.registries.api.ItemSpec;

import java.util.List;
import java.util.function.Consumer;

//? if <1.21.2 {
import net.minecraft.world.InteractionResultHolder;
//?}
//? if >=1.21.2 {
/*import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
*///?}
//? if >=1.21.5 {
/*import net.minecraft.world.item.component.TooltipDisplay;
*///?}

final class ModItem extends Item {
    private final ItemSpec spec;

    ModItem(ItemSpec spec) {
        super(properties(spec));
        this.spec = spec;
    }

    /** What every item needs, block items included. */
    static Item.Properties base(String modId, String name, String tab) {
        Item.Properties p = new Item.Properties();
        //? if >=1.21.2 {
        /*p.setId(ResourceKey.create(Registries.ITEM, Ids.of(modId + ":" + name)));
        *///?}
        Tabs.assign(p, modId, tab);
        return p;
    }

    private static Item.Properties properties(ItemSpec s) {
        Item.Properties p = base(s.modId(), s.name(), s.tab());
        if (s.durability() > 0) p.durability(s.durability());
        else p.stacksTo(s.stackSize());
        p.rarity(Rarity.valueOf(s.rarity().name()));
        if (s.isFireproof()) p.fireResistant();
        if (s.nutrition() > 0) {
            FoodProperties.Builder food = new FoodProperties.Builder().nutrition(s.nutrition());
            //? if >=1.20.5 {
            /*food.saturationModifier(s.saturation());
            if (s.isAlwaysEdible()) food.alwaysEdible();
            *///?} else {
            food.saturationMod(s.saturation());
            if (s.isAlwaysEdible()) food.alwaysEat();
            //?}
            p.food(food.build());
        }
        return p;
    }

    //? if >=1.21.2 {
    /*@Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (spec.use() == null) return super.use(level, player, hand);
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        return spec.use().use(new PlayerImpl(player)) ? InteractionResult.SUCCESS : InteractionResult.PASS;
    }
    *///?} else {
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (spec.use() == null) return super.use(level, player, hand);
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide()) return InteractionResultHolder.success(stack);
        return spec.use().use(new PlayerImpl(player)) ? InteractionResultHolder.consume(stack) : InteractionResultHolder.pass(stack);
    }
    //?}

    private void lines(Consumer<Component> out) {
        for (String key : spec.tooltip()) out.accept(Texts.translated(key).copy().withStyle(ChatFormatting.GRAY));
    }

    //? if >=1.21.5 {
    /*@Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> out, TooltipFlag flag) {
        lines(out);
    }
    *///?} elif >=1.20.5 {
    /*@Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> out, TooltipFlag flag) {
        lines(out::add);
    }
    *///?} else {
    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> out, TooltipFlag flag) {
        lines(out::add);
    }
    //?}
}