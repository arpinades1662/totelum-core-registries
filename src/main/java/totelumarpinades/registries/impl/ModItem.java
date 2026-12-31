package totelumarpinades.registries.impl;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import totelumarpinades.registries.api.ItemSpec;
import totelumarpinades.registries.api.Totelum;

import java.util.List;
import java.util.function.Consumer;

//? if <1.21.2 {
import net.minecraft.world.InteractionResultHolder;
//?}
//? if >=1.21.2 {
/*import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.Equippable;
*///?}
//? if >=1.21.4 {
/*import net.minecraft.world.item.equipment.EquipmentAssets;
*///?}
//? if >=1.21.5 {
/*import net.minecraft.world.item.component.TooltipDisplay;
*///?}

final class ModItem extends Item {
    /** Of what is worn: as leather. */
    static final int WORN_ENCHANTMENT = 15;

    private final ItemSpec spec;

    ModItem(ItemSpec spec) {
        super(properties(spec));
        this.spec = spec;
    }

    //? if <1.16 {
    /*// The game does not know about this yet: see EntityHooks.joined.
    static boolean fireproof(Item item) {
        return item instanceof ModItem && ((ModItem) item).spec.isFireproof() || item instanceof ModWear && ((ModWear) item).isFireproof();
    }
    *///?}

    /** What every item needs, block items included. */
    static Item.Properties base(String modId, String name, String tab) {
        Item.Properties p = new Item.Properties();
        //? if >=1.21.2 {
        /*p.setId(ResourceKey.create(Registries.ITEM, Ids.of(modId + ":" + name)));
        *///?}
        Tabs.assign(p, modId, tab);
        return p;
    }

    static Item.Properties properties(ItemSpec s) {
        Item.Properties p = base(s.modId(), s.name(), s.tab());
        if (s.durability() > 0) p.durability(s.durability());
        else p.stacksTo(s.stackSize());
        p.rarity(Rarity.valueOf(s.rarity().name()));
        //? if >=1.16
        if (s.isFireproof()) p.fireResistant();
        //? if >=1.14 {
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
        //?}
        //? if >=1.21.2 {
        /*if (s.wearSlot() != null) wear(p, s);
        *///?}
        return p;
    }

    //? if >=1.21.2 {
    /*// There is no class for what is worn: it is in its data.
    private static void wear(Item.Properties p, ItemSpec s) {
        ArmorType type = type(s);
        ResourceLocation id = Ids.of("minecraft:armor." + type.getName()), look = Ids.of(Totelum.ID + ":mesh");
        p.attributes(ItemAttributeModifiers.builder().add(Attributes.ARMOR, new AttributeModifier(id, s.protection(), AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.bySlot(type.getSlot())).build());
        p.enchantable(WORN_ENCHANTMENT);
        SoundEvent sound = (SoundEvent) Ids.find("minecraft:sound_event", s.wearSound());
        Equippable.Builder how = Equippable.builder(type.getSlot()).setEquipSound(sound == null ? SoundEvents.ARMOR_EQUIP_LEATHER : BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound));
        // Nobody has images with this name, and then the game draws nothing: Client.wear does. Without a name it would put the item itself on the head.
        //? if >=1.21.4 {
        how.setAsset(ResourceKey.create(EquipmentAssets.ROOT_ID, look));
        //?} else {
        /^how.setModel(look);
        ^///?}
        p.component(DataComponents.EQUIPPABLE, how.build());
        Object repair = s.repair() == null ? null : Ids.find("minecraft:item", s.repair());
        if (repair != null) p.repairable((Item) repair);
    }

    private static ArmorType type(ItemSpec s) {
        switch (s.wearSlot()) {
            case HEAD: return ArmorType.HELMET;
            case CHEST: return ArmorType.CHESTPLATE;
            case LEGS: return ArmorType.LEGGINGS;
            default: return ArmorType.BOOTS;
        }
    }
    *///?}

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
        //? if <1.14 {
        /*if (spec.use() == null && spec.nutrition() > 0) {
            boolean hungry = player.canEat(spec.isAlwaysEdible());
            if (hungry) player.startUsingItem(hand);
            return new InteractionResultHolder<>(hungry ? InteractionResult.SUCCESS : InteractionResult.FAIL, player.getItemInHand(hand));
        }
        *///?}
        if (spec.use() == null) return super.use(level, player, hand);
        ItemStack stack = player.getItemInHand(hand);
        //? if >=1.15 {
        if (level.isClientSide()) return InteractionResultHolder.success(stack);
        return spec.use().use(new PlayerImpl(player)) ? InteractionResultHolder.consume(stack) : InteractionResultHolder.pass(stack);
        //?} else {
        /*return new InteractionResultHolder<>(level.isClientSide() || spec.use().use(new PlayerImpl(player)) ? InteractionResult.SUCCESS : InteractionResult.PASS, stack);
        *///?}
    }
    //?}

    //? if <1.14 {
    /*// Food was a class of its own: this is what it did.
    @Override
    public int getUseDuration(ItemStack stack) {
        return spec.nutrition() > 0 ? 32 : super.getUseDuration(stack);
    }

    @Override
    public net.minecraft.item.EnumAction getUseAnimation(ItemStack stack) {
        return spec.nutrition() > 0 ? net.minecraft.item.EnumAction.EAT : super.getUseAnimation(stack);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity who) {
        if (spec.nutrition() <= 0) return super.finishUsingItem(stack, level, who);
        if (who instanceof Player) {
            Player p = (Player) who;
            p.getFoodData().eat(spec.nutrition(), spec.saturation());
            level.playSound(null, p.x, p.y, p.z, net.minecraft.sounds.SoundEvents.PLAYER_BURP, net.minecraft.sounds.SoundSource.PLAYERS, 0.5f, level.random.nextFloat() * 0.1f + 0.9f);
            p.awardStat(net.minecraft.stats.Stats.ITEM_USED.get(this));
            if (p instanceof net.minecraft.server.level.ServerPlayer) net.minecraft.advancements.CriteriaTriggers.CONSUME_ITEM.trigger((net.minecraft.server.level.ServerPlayer) p, stack);
        }
        stack.shrink(1);
        return stack;
    }
    *///?}

    //? if <1.16 {
    /*@Override
    public boolean interactEnemy(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        return interactLivingEntity(stack, player, target, hand) == InteractionResult.SUCCESS;
    }
    *///?}

    //? if >=1.16
    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (spec.useEntity() == null || hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        if (WorldImpl.of(player).isClientSide()) return InteractionResult.SUCCESS;
        return spec.useEntity().use(new PlayerImpl(player), new EntityImpl(target)) ? InteractionResult.SUCCESS : InteractionResult.PASS;
    }

    @Override
    public InteractionResult useOn(UseOnContext c) {
        if (spec.useBlock() == null || c.getHand() != InteractionHand.MAIN_HAND || c.getPlayer() == null) return InteractionResult.PASS;
        Level level = c.getLevel();
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        BlockPos at = c.getClickedPos(), next = at.relative(c.getClickedFace());
        boolean done = spec.useBlock().use(new PlayerImpl(c.getPlayer()), Refs.block(level, at, level.getBlockState(at)), Refs.block(level, next, level.getBlockState(next)));
        return done ? InteractionResult.SUCCESS : InteractionResult.PASS;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return spec.glint() != null && spec.glint().test(new ItemImpl(stack)) || super.isFoil(stack);
    }

    static void lines(ItemSpec spec, ItemStack stack, Consumer<Component> out) {
        for (String key : spec.tooltip()) out.accept(Texts.translated(key).copy().withStyle(ChatFormatting.GRAY));
        if (spec.info() != null) spec.info().accept(new ItemImpl(stack), line -> out.accept(Texts.plain(line).copy().withStyle(ChatFormatting.GRAY)));
    }

    //? if >=1.21.5 {
    /*@Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> out, TooltipFlag flag) {
        lines(spec, stack, out);
    }
    *///?} elif >=1.20.5 {
    /*@Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> out, TooltipFlag flag) {
        lines(spec, stack, out::add);
    }
    *///?} else {
    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> out, TooltipFlag flag) {
        lines(spec, stack, out::add);
    }
    //?}
}