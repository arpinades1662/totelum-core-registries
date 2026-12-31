package totelumarpinades.registries.impl;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
//? if >=1.16 {
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
//?}
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.chunk.LevelChunk;
import totelumarpinades.registries.api.EntityRef;
import totelumarpinades.registries.api.Gear;
import totelumarpinades.registries.api.GearSlot;

import java.util.ArrayList;
import java.util.List;

//? if >=1.19.3 {
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
//?} else {
/*import net.minecraft.core.Registry;
*///?}
//? if >=1.18.2 {
import net.minecraft.tags.TagKey;
//?} else {
/*import net.minecraft.tags.EntityTypeTags;
*///?}
import net.minecraft.tags.ItemTags;
//? if >=1.20.5 {
/*import net.minecraft.core.Holder;
*///?}
//? if >=1.21 {
/*import net.minecraft.core.HolderSet;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.item.enchantment.Enchantment;
import java.util.Optional;
*///?} else {
import net.minecraft.world.item.enchantment.EnchantmentInstance;
//?}
//? if >=1.21.2 {
/*import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.equipment.Equippable;
*///?} else {
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.ArmorItem;
//?}
//? if >=1.20.5 && <1.21.2 {
/*import net.minecraft.world.item.Equipable;
*///?}
//? if <1.19.4 {
/*import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShovelItem;
*///?}
//? if >=1.21.11 {
/*import net.minecraft.world.entity.monster.illager.AbstractIllager;
import net.minecraft.world.entity.monster.illager.SpellcasterIllager;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.level.gamerules.GameRules;
*///?} else {
import net.minecraft.world.entity.monster.AbstractIllager;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.SpellcasterIllager;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.GameRules;
//?}

/** What creatures fight with and how they come into the world. */
final class Fighting {
    /** Chunks around a player where the game makes mobs, the measure of its limits. */
    private static final int AREA = 17 * 17;
    private static final EquipmentSlot[] WORN = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    private Fighting() {
    }

    static EquipmentSlot slot(GearSlot s) {
        return EquipmentSlot.valueOf(s.name());
    }

    // ------------------------------------------------------------ attributes

    //? if >=1.20.5 {
    /*static Holder<Attribute> attribute(EntityRef.Attribute a) {
    *///?} else {
    static Attribute attribute(EntityRef.Attribute a) {
    //?}
        switch (a) {
            case MAX_HEALTH: return Attributes.MAX_HEALTH;
            case ATTACK_DAMAGE: return Attributes.ATTACK_DAMAGE;
            case MOVEMENT_SPEED: return Attributes.MOVEMENT_SPEED;
            case ARMOR: return Attributes.ARMOR;
            case ARMOR_TOUGHNESS: return Attributes.ARMOR_TOUGHNESS;
            case FOLLOW_RANGE: return Attributes.FOLLOW_RANGE;
            default: return Attributes.KNOCKBACK_RESISTANCE;
        }
    }

    /** Modifiers had a UUID until 1.20.6 and an id from 1.21 on. */
    private static Object key(AttributeModifier m) {
        //? if >=1.20.5 {
        /*return m.id();
        *///?} else {
        return m.getId();
        //?}
    }

    private static double amount(AttributeModifier m) {
        //? if >=1.20.5 {
        /*return m.amount();
        *///?} else {
        return m.getAmount();
        //?}
    }

    /** 0 is added, 1 multiplies the base and 2 multiplies everything. */
    private static int operation(AttributeModifier m) {
        //? if >=1.20.5 {
        /*return m.operation().ordinal();
        *///?} else {
        return m.getOperation().ordinal();
        //?}
    }

    private interface Each {
        void accept(Attribute what, AttributeModifier m);
    }

    private static void modifiers(ItemStack stack, EquipmentSlot at, Each each) {
        //? if >=1.20.5 {
        /*stack.forEachModifier(at, (what, m) -> each.accept(what.value(), m));
        *///?} else {
        //? if >=1.16 {
        stack.getAttributeModifiers(at).forEach(each::accept);
        //?} else {
        /*stack.getAttributeModifiers(at).forEach((name, m) -> {
            for (Attribute a : KNOWN) if (a.getName().equals(name)) each.accept(a, m);
        });
        *///?}
        //?}
    }

    //? if <1.16 {
    /*// The items only say the names of what they change.
    private static final Attribute[] KNOWN = {Attributes.MAX_HEALTH, Attributes.ATTACK_DAMAGE, Attributes.MOVEMENT_SPEED, Attributes.ARMOR,
            Attributes.ARMOR_TOUGHNESS, Attributes.FOLLOW_RANGE, Attributes.KNOCKBACK_RESISTANCE, Attributes.ATTACK_SPEED};
    *///?}

    static double bare(LivingEntity e, EntityRef.Attribute a) {
        AttributeInstance i = e.getAttribute(attribute(a));
        if (i == null) return 0;
        Attribute wanted = i.getAttribute()/*? if >=1.20.5 {*//*.value()*//*?}*/;
        List<Object> worn = new ArrayList<>();
        for (EquipmentSlot s : EquipmentSlot.values()) {
            modifiers(e.getItemBySlot(s), s, (what, m) -> {
                if (what == wanted) worn.add(key(m));
            });
        }
        double add = i.getBaseValue(), base = 0, total = 1;
        for (AttributeModifier m : i.getModifiers()) {
            if (worn.contains(key(m))) continue;
            if (operation(m) == 0) add += amount(m);
            else if (operation(m) == 1) base += amount(m);
            else total *= 1 + amount(m);
        }
        return wanted.sanitizeValue(add * (1 + base) * total);
    }

    static void modify(LivingEntity e, EntityRef.Attribute a, String id, boolean times, double amount) {
        AttributeInstance i = e.getAttribute(attribute(a));
        if (i == null || Double.isNaN(amount) || Double.isInfinite(amount)) return;
        //? if >=1.21 {
        /*if (amount == 0) i.removeModifier(Ids.of(id));
        else i.addOrReplacePermanentModifier(new AttributeModifier(Ids.of(id), amount, times ? AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL : AttributeModifier.Operation.ADD_VALUE));
        *///?} else {
        java.util.UUID key = java.util.UUID.nameUUIDFromBytes(id.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        i.removeModifier(key);
        if (amount != 0) i.addPermanentModifier(new AttributeModifier(key, id, amount, AttributeModifier.Operation.values()[times ? 2 : 0]));
        //?}
    }

    // ------------------------------------------------------------ gear

    /** Where a mob would wear it, or the main hand. */
    private static EquipmentSlot worn(ItemStack stack) {
        //? if >=1.21.2 {
        /*Equippable e = stack.get(DataComponents.EQUIPPABLE);
        EquipmentSlot at = e == null ? EquipmentSlot.MAINHAND : e.slot();
        *///?} elif >=1.20.5 {
        /*Equipable e = Equipable.get(stack);
        EquipmentSlot at = e == null ? EquipmentSlot.MAINHAND : e.getEquipmentSlot();
        *///?} else {
        EquipmentSlot at = Mob.getEquipmentSlotForItem(stack);
        //?}
        for (EquipmentSlot s : WORN) if (s == at) return at;
        return EquipmentSlot.MAINHAND;
    }

    /** The same for all the pieces of a set. */
    private static String family(ItemStack stack, String id) {
        String mod = id.substring(0, id.indexOf(':'));
        //? if >=1.21.4 {
        /*Equippable e = stack.get(DataComponents.EQUIPPABLE);
        return e == null ? mod : e.assetId().map(Ids::of).orElse(mod);
        *///?} elif >=1.21.2 {
        /*Equippable e = stack.get(DataComponents.EQUIPPABLE);
        return e == null ? mod : e.model().map(Object::toString).orElse(mod);
        *///?} elif >=1.20.5 {
        /*return stack.getItem() instanceof ArmorItem ? ((ArmorItem) stack.getItem()).getMaterial().getRegisteredName() : mod;
        *///?} else {
        if (!(stack.getItem() instanceof ArmorItem)) return mod;
        // Those of the mods already carry the name of the mod, or should.
        //? if >=1.17 {
        String name = ((ArmorItem) stack.getItem()).getMaterial().getName();
        //?} else {
        /*// Its getName is not there in a dedicated server.
        Object m = ((ArmorItem) stack.getItem()).getMaterial();
        String name = m instanceof Enum ? ((Enum<?>) m).name().toLowerCase(java.util.Locale.ROOT) : m.toString();
        *///?}
        return name.indexOf(':') < 0 ? mod + ":" + name : name;
        //?}
    }

    private static boolean tool(ItemStack stack) {
        //? if >=1.19.4 {
        return stack.is(ItemTags.PICKAXES) || stack.is(ItemTags.SHOVELS) || stack.is(ItemTags.HOES);
        //?} else {
        /*return stack.getItem() instanceof PickaxeItem || stack.getItem() instanceof ShovelItem || stack.getItem() instanceof HoeItem;
        *///?}
    }

    static Gear gear(ItemStack stack) {
        Item item = stack.getItem();
        EquipmentSlot at = worn(stack);
        // Added, and multiplied: armor, toughness, damage, speed.
        double[] add = new double[4], times = {1, 1, 1, 1};
        Object[] known = {Attributes.ARMOR, Attributes.ARMOR_TOUGHNESS, Attributes.ATTACK_DAMAGE, Attributes.ATTACK_SPEED};
        //? if >=1.20.5
        /*for (int i = 0; i < 4; i++) known[i] = ((Holder<?>) known[i]).value();*/
        modifiers(stack, at, (what, m) -> {
            for (int i = 0; i < 4; i++) {
                if (what != known[i]) continue;
                if (operation(m) == 0) add[i] += amount(m);
                else times[i] *= 1 + amount(m);
            }
        });
        double armor = add[0] * times[0], toughness = add[1] * times[1], damage = (1 + add[2]) * times[2] - 1, speed = Math.max(0.1, (4 + add[3]) * times[3]);
        Gear.Kind kind = Gear.Kind.OTHER;
        if (at != EquipmentSlot.MAINHAND) kind = armor > 0 ? Gear.Kind.ARMOR : Gear.Kind.OTHER;
        else if (item instanceof BowItem) kind = Gear.Kind.BOW;
        else if (item instanceof CrossbowItem) kind = Gear.Kind.CROSSBOW;
        else if (item instanceof TridentItem) kind = Gear.Kind.TRIDENT;
        else if (item instanceof ProjectileWeaponItem) kind = Gear.Kind.OTHER;
        else if (tool(stack)) kind = Gear.Kind.TOOL;
        else if (damage >= 1.5 && stack.getMaxStackSize() == 1) kind = Gear.Kind.MELEE;
        String id = ItemImpl.idOf(stack);
        int levels = 0;
        //? if >=1.20.5 {
        /*for (var e : stack.getEnchantments().entrySet()) levels += e.getIntValue();
        *///?} else {
        for (int l : EnchantmentHelper.getEnchantments(stack).values()) levels += l;
        //?}
        return new Gear(id, kind, GearSlot.valueOf(at.name()), armor, toughness, damage, speed, family(stack, id), levels, stack.getRarity() == Rarity.EPIC);
    }

    static List<Gear> allGear() {
        List<Gear> all = new ArrayList<>();
        //? if >=1.19.3 {
        for (Item item : BuiltInRegistries.ITEM) {
        //?} else {
        /*for (Item item : Registry.ITEM) {
        *///?}
            try {
                ItemStack stack = new ItemStack(item);
                Gear g = stack.isEmpty() ? null : gear(stack);
                if (g != null && g.kind != Gear.Kind.OTHER) all.add(g);
            } catch (RuntimeException | LinkageError e) {
                // An item of another mod that cannot be looked at like this: better without it than without the game.
                org.apache.logging.log4j.LogManager.getLogger("totelumregistries").warn("Cannot tell what {} is worth", item, e);
            }
        }
        return all;
    }

    static void enchant(ItemStack stack, ServerLevel level, int power) {
        if (stack.isEmpty() || power <= 0) return;
        //? if >=1.21 {
        /*//? if >=1.21.2 {
        /^Optional<HolderSet.Named<Enchantment>> some = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(EnchantmentTags.ON_RANDOM_LOOT);
        ^///?} else {
        Optional<HolderSet.Named<Enchantment>> some = level.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getTag(EnchantmentTags.ON_RANDOM_LOOT);
        //?}
        if (!some.isPresent()) return;
        EnchantmentHelper.enchantItem(level.getRandom(), stack, power, some.get().stream().filter(e -> !e.is(EnchantmentTags.CURSE)));
        *///?} else {
        // Here the curses cannot be left out beforehand: if there is nothing else, another try.
        boolean done = false;
        for (int tries = 0; tries < 20 && !done; tries++) {
            for (EnchantmentInstance e : EnchantmentHelper.selectEnchantment(/*? if >=1.20.5 {*//*level.enabledFeatures(), *//*?}*/level.getRandom(), stack, power, true)) {
                if (e.enchantment.isCurse()) continue;
                stack.enchant(e.enchantment, e.level);
                done = true;
            }
        }
        //?}
    }

    static boolean itemIn(ItemStack stack, String tag) {
        //? if >=1.19.3 {
        return stack.is(TagKey.create(Registries.ITEM, Ids.of(tag)));
        //?} elif >=1.18.2 {
        /*return stack.is(TagKey.create(Registry.ITEM_REGISTRY, Ids.of(tag)));
        *///?} else {
        /*return ItemTags.getAllTags().getTagOrEmpty(Ids.of(tag)).contains(stack.getItem());
        *///?}
    }

    static boolean typeIn(Entity e, String tag) {
        //? if >=1.19.3 {
        return e.getType().builtInRegistryHolder().is(TagKey.create(Registries.ENTITY_TYPE, Ids.of(tag)));
        //?} elif >=1.18.2 {
        /*return e.getType().builtInRegistryHolder().is(TagKey.create(Registry.ENTITY_TYPE_REGISTRY, Ids.of(tag)));
        *///?} else {
        /*return EntityTypeTags.getAllTags().getTagOrEmpty(Ids.of(tag)).contains(e.getType());
        *///?}
    }

    static void setGear(Mob m, GearSlot at, ItemStack stack, float chance) {
        m.setItemSlot(slot(at), stack);
        m.setDropChance(slot(at), chance);
    }

    // ------------------------------------------------------------ creatures

    static EntityRef.Arms arms(LivingEntity e) {
        if (!(e instanceof Mob) || e instanceof SpellcasterIllager) return EntityRef.Arms.NONE;
        ItemStack held = e.getMainHandItem();
        if (held.getItem() instanceof BowItem) return EntityRef.Arms.BOW;
        if (held.getItem() instanceof CrossbowItem) return EntityRef.Arms.CROSSBOW;
        if (held.getItem() instanceof TridentItem) return EntityRef.Arms.TRIDENT;
        if (e instanceof Zombie || e instanceof AbstractSkeleton || piglin(e) || e instanceof AbstractIllager) return EntityRef.Arms.MELEE;
        // Those of other mods: whoever comes with a weapon in its hand knows how to use it.
        return !held.isEmpty() && gear(held).kind == Gear.Kind.MELEE ? EntityRef.Arms.MELEE : EntityRef.Arms.NONE;
    }

    private static boolean piglin(LivingEntity e) {
        //? if >=1.16 {
        return e instanceof AbstractPiglin;
        //?} else {
        /*return false;
        *///?}
    }

    static boolean showsArmor(LivingEntity e) {
        if (e instanceof AbstractIllager) return false;
        if (e instanceof Zombie || e instanceof AbstractSkeleton || piglin(e)) return true;
        for (EquipmentSlot s : WORN) if (!e.getItemBySlot(s).isEmpty()) return true;
        return false;
    }

    static boolean effect(LivingEntity e, String id, int ticks, int level, boolean particles) {
        MobEffect effect = (MobEffect) Ids.find("minecraft:mob_effect", id);
        if (effect == null) return false;
        //? if >=1.19.4 {
        int length = ticks < 0 ? MobEffectInstance.INFINITE_DURATION : ticks;
        //?} else {
        /*// More than three years of playing.
        int length = ticks < 0 ? Integer.MAX_VALUE : ticks;
        *///?}
        //? if >=1.20.5 {
        /*return e.addEffect(new MobEffectInstance(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(effect), length, level, false, particles));
        *///?} else {
        return e.addEffect(new MobEffectInstance(effect, length, level, false, particles));
        //?}
    }

    // ------------------------------------------------------------ appearing

    static EntityRef spawnReady(ServerLevel level, String type, double x, double y, double z, float yaw) {
        EntityType<?> t = (EntityType<?>) Ids.find("minecraft:entity_type", type);
        //? if >=1.20.5 {
        /*if (t == null || !level.noCollision(t.getSpawnAABB(x, y, z))) return null;
        *///?} elif <1.14 {
        /*if (t == null) return null;
        *///?} else {
        if (t == null || !level.noCollision(t.getAABB(x, y, z))) return null;
        //?}
        //? if >=1.21.2 {
        /*Entity e = t.create(level, EntitySpawnReason.EVENT);
        *///?} else {
        Entity e = t.create(level);
        //?}
        if (e == null) return null;
        //? if >=1.21.5 {
        /*e.snapTo(x, y, z, yaw, 0);
        *///?} else {
        e.moveTo(x, y, z, yaw, 0);
        //?}
        //? if <1.14 {
        /*// Until it is there, nobody knows how big it is.
        if (!level.noCollision(e, e.getBoundingBox())) return null;
        *///?}
        if (e instanceof Mob) {
            Mob m = (Mob) e;
            //? if >=1.16
            if (m instanceof AbstractPiglin) ((AbstractPiglin) m).setImmuneToZombification(true);
            m.setYHeadRot(yaw);
            finish(m, level);
        }
        if (gone(e) || !enter(e, level)) return null;
        return entered(e) ? new EntityImpl(e) : null;
    }

    /** With all those that ride it. */
    private static boolean enter(Entity e, ServerLevel level) {
        //? if >=1.16.2 {
        return level.tryAddFreshEntityWithPassengers(e);
        //?} else {
        /*if (level.getEntity(e.getUUID()) != null || !level.addFreshEntity(e)) return false;
        for (Entity rider : e.getPassengers()) enter(rider, level);
        return true;
        *///?}
    }

    /** The gear and the rest of what the game gives to those that appear, with what other mods have to say about it. */
    private static void finish(Mob m, ServerLevel level) {
        net.minecraft.world.DifficultyInstance here = level.getCurrentDifficultyAt(/*? if >=1.16 {*/m.blockPosition()/*?} else {*//*new BlockPos(m)*//*?}*/);
        //? if neoforge && >=1.21.2 {
        /*net.neoforged.neoforge.event.EventHooks.finalizeMobSpawn(m, level, here, EntitySpawnReason.EVENT, null);
        *///?} elif neoforge && >=1.20.6 {
        /*net.neoforged.neoforge.event.EventHooks.finalizeMobSpawn(m, level, here, MobSpawnType.EVENT, null);
        *///?} elif neoforge && >=1.20.5 {
        /*net.neoforged.neoforge.event.EventHooks.onFinalizeSpawn(m, level, here, MobSpawnType.EVENT, null);
        *///?} elif neoforge {
        /*net.neoforged.neoforge.event.EventHooks.onFinalizeSpawn(m, level, here, MobSpawnType.EVENT, null, null);
        *///?} elif forge && >=1.21.2 {
        /*net.minecraftforge.event.ForgeEventFactory.onFinalizeSpawn(m, level, here, EntitySpawnReason.EVENT, null);
        *///?} elif forge && >=1.20.5 {
        /*net.minecraftforge.event.ForgeEventFactory.onFinalizeSpawn(m, level, here, MobSpawnType.EVENT, null);
        *///?} elif forge && >=1.19.4 {
        /*net.minecraftforge.event.ForgeEventFactory.onFinalizeSpawn(m, level, here, MobSpawnType.EVENT, null, null);
        *///?} elif forge {
        /*if (net.minecraftforge.event.ForgeEventFactory.doSpecialSpawn(m, level, (float) m.getX(), (float) m.getY(), (float) m.getZ(), null, MobSpawnType.EVENT)) return;
        m.finalizeSpawn(level, here, MobSpawnType.EVENT, null, null);
        *///?} elif >=1.21.2 {
        /*m.finalizeSpawn(level, here, EntitySpawnReason.EVENT, null);
        *///?} elif >=1.20.5 {
        /*m.finalizeSpawn(level, here, MobSpawnType.EVENT, null);
        *///?} else {
        m.finalizeSpawn(level, here, MobSpawnType.EVENT, null, null);
        //?}
    }

    private static boolean gone(Entity e) {
        //? if >=1.17 {
        return e.isRemoved();
        //?} else {
        /*return e.removed;
        *///?}
    }

    /** Another mod can say no at the last moment. */
    private static boolean entered(Entity e) {
        //? if neoforge && >=1.21 {
        /*return e.isAddedToLevel();
        *///?} elif neoforge {
        /*return e.isAddedToWorld();
        *///?} elif forge && >=26.1 {
        /*return e.isAddedToLevel();
        *///?} elif forge {
        /*return e.isAddedToWorld();
        *///?} else {
        return !gone(e);
        //?}
    }

    static List<EntityRef> spawnNaturally(ServerLevel level, BlockPos at) {
        List<EntityRef> born = new ArrayList<>();
        LevelChunk chunk = WorldImpl.chunk(level, at.getX() >> 4, at.getZ() >> 4);
        //? if >=1.17 {
        if (chunk == null || level.isOutsideBuildHeight(at) || !level.isPositionEntityTicking(at)) return born;
        //?} else {
        /*if (chunk == null || net.minecraft.world.level.Level.isOutsideBuildHeight(at) || !ticks(level, at)) return born;
        *///?}
        //? if >=26.3 {
        /*NaturalSpawner.spawnCategoryForPosition(MobCategory.MONSTER, level, chunk, at, (type, world, where, c) -> true, (mob, c) -> born.add(new EntityImpl(mob)));
        *///?} else {
        //? if >=1.16 {
        NaturalSpawner.spawnCategoryForPosition(MobCategory.MONSTER, level, chunk, at, (type, where, c) -> true, (mob, c) -> born.add(new EntityImpl(mob)));
        //?} else {
        /*if (!level.getBlockState(at).isRedstoneConductor(level, at)) for (int pack = 0; pack < 3; pack++) pack(level, chunk, at, born);
        *///?}
        //?}
        return born;
    }

    //? if <1.17 && >=1.14 {
    /*private static boolean ticks(ServerLevel level, BlockPos at) {
        //? if >=1.14.1 {
        return level.getChunkSource().isEntityTickingChunk(new net.minecraft.world.level.ChunkPos(at));
        //?} else {
        /^// It only told it of those that were already there: a mark to ask with.
        Entity mark = new net.minecraft.world.entity.item.ItemEntity(level, at.getX(), at.getY(), at.getZ());
        return level.getChunkSource().isEntityTickingChunk(mark);
        ^///?}
    }
    *///?}
    //? if <1.14 {
    /*private static boolean ticks(ServerLevel level, BlockPos at) {
        net.minecraft.server.management.PlayerChunkMapEntry c = level.getPlayerChunkMap().getEntry(at.getX() >> 4, at.getZ() >> 4);
        return c != null && c.isSentToPlayers();
    }

    // One of the three packs that the game tries around a place, without its limit.
    private static void pack(ServerLevel level, LevelChunk chunk, BlockPos at, List<EntityRef> born) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        java.util.Random random = level.random;
        net.minecraft.world.level.biome.Biome.SpawnerData kind = null;
        net.minecraft.world.entity.SpawnGroupData shared = null;
        int x = at.getX(), y = at.getY(), z = at.getZ(), most = (int) Math.ceil(Math.random() * 4);
        for (int i = 0; i < most; i++) {
            x += random.nextInt(6) - random.nextInt(6);
            z += random.nextInt(6) - random.nextInt(6);
            p.set(x, y, z);
            double cx = x + 0.5, cz = z + 0.5;
            net.minecraft.world.entity.player.Player near = level.getNearestPlayer(cx, y, cz, -1, e -> !((net.minecraft.world.entity.player.Player) e).isSpectator());
            if (near == null) continue;
            double far = near.distanceToSqr(cx, y, cz);
            BlockPos start = level.getSharedSpawnPos();
            double sx = start.getX() - cx, sy = start.getY() - y, sz = start.getZ() - cz;
            if (far <= 576 || sx * sx + sy * sy + sz * sz < 576) continue;
            if ((x >> 4 != at.getX() >> 4 || z >> 4 != at.getZ() >> 4) && !ticks(level, p)) continue;
            if (kind == null) {
                kind = level.getSpawnListEntryForTypeAt(MobCategory.MONSTER, p);
                if (kind == null) return;
                most = kind.minCount + random.nextInt(1 + kind.maxCount - kind.minCount);
            }
            if (!level.canCreatureTypeSpawnHere(MobCategory.MONSTER, kind, p)) continue;
            net.minecraft.world.entity.SpawnPlacements.Type place = net.minecraft.world.entity.SpawnPlacements.getPlacementType(kind.type);
            if (place == null || !NaturalSpawner.isSpawnPositionOk(place, level, p, kind.type)) continue;
            Mob m = kind.type.create(level);
            if (m == null) return;
            m.moveTo(cx, y, cz, random.nextFloat() * 360, 0);
            if (far > 16384 && m.canDespawn()) continue;
            net.minecraftforge.eventbus.api.Event.Result said = net.minecraftforge.event.ForgeEventFactory.canEntitySpawn(m, level, cx, y, cz, null);
            if (said == net.minecraftforge.eventbus.api.Event.Result.DENY) continue;
            if (said == net.minecraftforge.eventbus.api.Event.Result.DEFAULT && (!m.canSpawn(level, false) || !m.checkSpawnObstruction(level))) continue;
            if (!net.minecraftforge.event.ForgeEventFactory.doSpecialSpawn(m, level, (float) cx, y, (float) cz, null))
                shared = m.onInitialSpawn(level.getCurrentDifficultyAt(new BlockPos(m)), shared, null);
            if (!m.checkSpawnObstruction(level)) continue;
            if (level.addEntity(m)) born.add(new EntityImpl(m));
            if (born.size() >= m.getMaxSpawnClusterSize()) return;
        }
    }
    *///?}
    //? if <1.16 && >=1.14 {
    /*// One of the three packs that the game tries around a place. It did it all by itself, without saying whom it brought.
    private static void pack(ServerLevel level, LevelChunk chunk, BlockPos at, List<EntityRef> born) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        java.util.Random random = level.random;
        net.minecraft.world.level.biome.Biome.SpawnerData kind = null;
        net.minecraft.world.entity.SpawnGroupData shared = null;
        int x = at.getX(), y = at.getY(), z = at.getZ(), most = (int) Math.ceil(Math.random() * 4), brought = 0;
        for (int i = 0; i < most; i++) {
            x += random.nextInt(6) - random.nextInt(6);
            z += random.nextInt(6) - random.nextInt(6);
            p.set(x, y, z);
            double cx = x + 0.5, cz = z + 0.5;
            net.minecraft.world.entity.player.Player near = level.getNearestPlayerIgnoreY(cx, cz, -1);
            if (near == null) continue;
            double far = near.distanceToSqr(cx, y, cz);
            if (far <= 576 || level.getSharedSpawnPos().closerThan(new net.minecraft.world.phys.Vec3(cx, y, cz), 24)) continue;
            net.minecraft.world.level.ChunkPos there = new net.minecraft.world.level.ChunkPos(p);
            if (!there.equals(chunk.getPos()) && !ticks(level, p)) continue;
            List<net.minecraft.world.level.biome.Biome.SpawnerData> all = level.getChunkSource().getGenerator().getMobsAt(MobCategory.MONSTER, p);
            if (kind == null) {
                if (all.isEmpty()) return;
                kind = net.minecraft.util.WeighedRandom.getRandomItem(random, all);
                most = kind.minCount + random.nextInt(1 + kind.maxCount - kind.minCount);
            }
            EntityType<?> type = kind.type;
            if (type.getCategory() == MobCategory.MISC || !type.canSummon() || !all.contains(kind)) continue;
            //? if >=1.14.4
            if (!type.canSpawnFarFromPlayer() && far > 16384) continue;
            net.minecraft.world.entity.SpawnPlacements.Type place = net.minecraft.world.entity.SpawnPlacements.getPlacementType(type);
            if (place == null || !NaturalSpawner.isSpawnPositionOk(place, level, p, type)) continue;
            //? if >=1.14.3
            if (!net.minecraft.world.entity.SpawnPlacements.checkSpawnRules(type, level, MobSpawnType.NATURAL, p, random)) continue;
            if (!level.noCollision(type.getAABB(cx, y, cz))) continue;
            Entity e = type.create(level);
            if (!(e instanceof Mob)) return;
            Mob m = (Mob) e;
            m.moveTo(cx, y, cz, random.nextFloat() * 360, 0);
            if (far > 16384 && m.removeWhenFarAway(far)) continue;
            //? if forge {
            /^int said = net.minecraftforge.common.ForgeHooks.canEntitySpawn(m, level, cx, y, cz, null, MobSpawnType.NATURAL);
            if (said == -1 || said == 0 && (!m.checkSpawnRules(level, MobSpawnType.NATURAL) || !m.checkSpawnObstruction(level))) continue;
            if (!net.minecraftforge.event.ForgeEventFactory.doSpecialSpawn(m, level, (float) cx, y, (float) cz, null, MobSpawnType.NATURAL))
            ^///?} else {
            if (!m.checkSpawnRules(level, MobSpawnType.NATURAL) || !m.checkSpawnObstruction(level)) continue;
            //?}
            shared = m.finalizeSpawn(level, level.getCurrentDifficultyAt(new BlockPos(m)), MobSpawnType.NATURAL, shared, null);
            brought++;
            if (level.addFreshEntity(m)) born.add(new EntityImpl(m));
            if (born.size() >= m.getMaxSpawnClusterSize() || m.isMaxGroupSizeReached(brought)) return;
        }
    }
    *///?}

    static int monsters(ServerLevel level) {
        //? if >=1.16 {
        NaturalSpawner.SpawnState s = level.getChunkSource().getLastSpawnState();
        return s == null ? 0 : s.getMobCategoryCounts().getInt(MobCategory.MONSTER);
        //?} else {
        /*return level.getMobCategoryCounts().getInt(MobCategory.MONSTER);
        *///?}
    }

    static int monsterLimit(ServerLevel level) {
        //? if >=1.16 {
        NaturalSpawner.SpawnState s = level.getChunkSource().getLastSpawnState();
        if (s == null) return 0;
        //?}
        //? if >=1.17 {
        int chunks = s.getSpawnableChunkCount();
        //?} else {
        /*// It knows, but a dedicated server cannot ask: those that have a player at eight chunks or less.
        java.util.Set<Long> all = new java.util.HashSet<>();
        for (ServerPlayer p : level.players()) {
            if (p.isSpectator()) continue;
            for (int x = -8; x <= 8; x++) for (int z = -8; z <= 8; z++) all.add(net.minecraft.world.level.ChunkPos.asLong(p.xChunk + x, p.zChunk + z));
        }
        int chunks = all.size();
        *///?}
        return MobCategory.MONSTER.getMaxInstancesPerChunk() * chunks / AREA;
    }

    static boolean spawnsMobs(ServerLevel level) {
        //? if >=1.21.11 {
        /*return level.getGameRules().get(GameRules.SPAWN_MOBS) && level.getGameRules().get(GameRules.SPAWN_MONSTERS);
        *///?} else {
        return level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING);
        //?}
    }

    static long playedTicks(ServerPlayer p) {
        //? if >=1.17 {
        return p.getStats().getValue(Stats.CUSTOM.get(Stats.PLAY_TIME));
        //?} else {
        /*return p.getStats().getValue(Stats.CUSTOM.get(Stats.PLAY_ONE_MINUTE));
        *///?}
    }
}
