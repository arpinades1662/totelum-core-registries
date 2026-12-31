package totelumarpinades.registries.impl;

import com.google.common.collect.Multimap;
import net.minecraft.enchantment.EnchantmentData;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EntityList;
/*? if >=1.8 {*/import net.minecraft.entity.EntitySpawnPlacementRegistry;/*?}*/
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
//? if >=1.12 {
import net.minecraft.entity.monster.AbstractIllager;
//?}
//? if >=1.11 {
import net.minecraft.entity.monster.AbstractSkeleton;
//?}
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.monster.EntityPigZombie;
//? if >=1.10 {
import net.minecraft.entity.monster.EntityPolarBear;
//?}
//? if >=1.12 {
import net.minecraft.entity.monster.EntitySpellcasterIllager;
//?}
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemTool;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.stats.StatList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.WorldEntitySpawner;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.fml.common.eventhandler.Event;
import totelumarpinades.registries.api.EntityRef;
import totelumarpinades.registries.api.Gear;
import totelumarpinades.registries.api.GearSlot;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

/** What creatures fight with and how they come into the world. */
final class Fighting {
    /** Chunks around a player where the game makes mobs, the measure of its limits. */
    private static final int AROUND = 8, AREA = 17 * 17;
    private static final EntityEquipmentSlot[] WORN = {EntityEquipmentSlot.HEAD, EntityEquipmentSlot.CHEST, EntityEquipmentSlot.LEGS, EntityEquipmentSlot.FEET};

    private Fighting() {
    }

    static EntityEquipmentSlot slot(GearSlot s) {
        return EntityEquipmentSlot.valueOf(s.name());
    }

    static double bare(EntityLivingBase e, IAttribute a) {
        IAttributeInstance i = e.getEntityAttribute(a);
        if (i == null) return 0;
        Set<UUID> worn = new HashSet<>();
        for (EntityEquipmentSlot s : EntityEquipmentSlot.values()) {
            for (AttributeModifier m : e.getItemStackFromSlot(s).getAttributeModifiers(s).get(a.getName())) worn.add(m.getID());
        }
        double add = i.getBaseValue(), base = 0, total = 1;
        for (AttributeModifier m : i.getModifiers()) {
            if (worn.contains(m.getID())) continue;
            if (m.getOperation() == 0) add += m.getAmount();
            else if (m.getOperation() == 1) base += m.getAmount();
            else total *= 1 + m.getAmount();
        }
        return a.clampValue(add * (1 + base) * total);
    }

    static void modify(EntityLivingBase e, IAttribute a, String id, boolean times, double amount) {
        IAttributeInstance i = e.getEntityAttribute(a);
        if (i == null || Double.isNaN(amount) || Double.isInfinite(amount)) return;
        UUID key = UUID.nameUUIDFromBytes(id.getBytes(StandardCharsets.UTF_8));
        AttributeModifier before = i.getModifier(key);
        if (before != null) i.removeModifier(before);
        if (amount != 0) i.applyModifier(new AttributeModifier(key, id, amount, times ? 2 : 0));
    }

    static Gear gear(ItemStack stack) {
        Item item = stack.getItem();
        EntityEquipmentSlot at = EntityLiving.getSlotForItemStack(stack);
        if (at.getSlotType() != EntityEquipmentSlot.Type.ARMOR) at = EntityEquipmentSlot.MAINHAND;
        Multimap<String, AttributeModifier> all = stack.getAttributeModifiers(at);
        double armor = worth(all, SharedMonsterAttributes.ARMOR, 0), toughness = worth(all, SharedMonsterAttributes.ARMOR_TOUGHNESS, 0);
        double damage = worth(all, SharedMonsterAttributes.ATTACK_DAMAGE, 1) - 1, speed = Math.max(0.1, worth(all, SharedMonsterAttributes.ATTACK_SPEED, 4));
        Gear.Kind kind = Gear.Kind.OTHER;
        if (at != EntityEquipmentSlot.MAINHAND) kind = armor > 0 ? Gear.Kind.ARMOR : Gear.Kind.OTHER;
        else if (item instanceof ItemBow) kind = Gear.Kind.BOW;
        else if (item instanceof ItemHoe || item instanceof ItemTool && !(item instanceof ItemAxe)) kind = Gear.Kind.TOOL;
        else if (damage >= 1.5 && stack.getMaxStackSize() == 1) kind = Gear.Kind.MELEE;
        String id = ItemImpl.idOf(stack), family = id.substring(0, id.indexOf(':'));
        if (item instanceof ItemArmor) {
            // Its getName is not there in a dedicated server.
            String name = ((ItemArmor) item).getArmorMaterial().name().toLowerCase(java.util.Locale.ROOT);
            family = name.indexOf(':') < 0 ? family + ":" + name : name;
        }
        int levels = 0;
        for (int l : EnchantmentHelper.getEnchantments(stack).values()) levels += l;
        return new Gear(id, kind, GearSlot.valueOf(at.name()), armor, toughness, damage, speed, family, levels, stack.getRarity() == EnumRarity.EPIC);
    }

    /** Added, and multiplied. */
    private static double worth(Multimap<String, AttributeModifier> all, IAttribute a, double base) {
        double times = 1;
        for (AttributeModifier m : all.get(a.getName())) {
            if (m.getOperation() == 0) base += m.getAmount();
            else times *= 1 + m.getAmount();
        }
        return base * times;
    }

    static List<Gear> allGear() {
        List<Gear> all = new ArrayList<>();
        for (Object one : Item.REGISTRY) {
            Item item = (Item) one;
            try {
                ItemStack stack = new ItemStack(item);
                Gear g = stack.isEmpty() ? null : gear(stack);
                if (g != null && g.kind != Gear.Kind.OTHER) all.add(g);
            } catch (RuntimeException | LinkageError e) {
                // An item of another mod that cannot be looked at like this: better without it than without the game.
                org.apache.logging.log4j.LogManager.getLogger("totelumregistries").warn("Cannot tell what {} is worth", item.getRegistryName(), e);
            }
        }
        return all;
    }

    static void enchant(ItemStack stack, Random random, int power) {
        if (stack.isEmpty() || power <= 0) return;
        // The curses cannot be left out beforehand: if there is nothing else, another try.
        boolean done = false;
        for (int tries = 0; tries < 20 && !done; tries++) {
            for (EnchantmentData e : EnchantmentHelper.buildEnchantmentList(random, stack, power/*? if >=1.9 {*/, true/*?}*/)) {
                if (e.enchantment.isCurse()) continue;
                stack.addEnchantment(e.enchantment, e.enchantmentLevel);
                done = true;
            }
        }
    }

    private static boolean isIllager(Entity e) {
        /*? if >=1.12 {*/return e instanceof AbstractIllager;/*?}*/
        /*? if >=1.11 <1.12 {*//*return e instanceof net.minecraft.entity.monster.EntityVindicator || isCaster(e);*//*?}*/
        /*? if <1.11 {*//*return false;*//*?}*/
    }

    private static boolean isCaster(Entity e) {
        /*? if >=1.12 {*/return e instanceof EntitySpellcasterIllager;/*?}*/
        /*? if >=1.11 <1.12 {*//*return e instanceof net.minecraft.entity.monster.EntityEvoker;*//*?}*/
        /*? if <1.11 {*//*return false;*//*?}*/
    }

    private static boolean isSkeleton(Entity e) {
        return e instanceof /*? if >=1.11 {*/AbstractSkeleton/*?} else {*//*net.minecraft.entity.monster.EntitySkeleton*//*?}*/;
    }

    static EntityRef.Arms arms(EntityLivingBase e) {
        if (!(e instanceof EntityLiving) || isCaster(e)) return EntityRef.Arms.NONE;
        ItemStack held = e.getHeldItemMainhand();
        if (held.getItem() instanceof ItemBow) return EntityRef.Arms.BOW;
        if (e instanceof EntityZombie || isSkeleton(e) || isIllager(e)) return EntityRef.Arms.MELEE;
        // Those of other mods: whoever comes with a weapon in its hand knows how to use it.
        return !held.isEmpty() && gear(held).kind == Gear.Kind.MELEE ? EntityRef.Arms.MELEE : EntityRef.Arms.NONE;
    }

    static boolean showsArmor(EntityLivingBase e) {
        if (isIllager(e)) return false;
        if (e instanceof EntityZombie || isSkeleton(e)) return true;
        for (EntityEquipmentSlot s : WORN) if (!e.getItemStackFromSlot(s).isEmpty()) return true;
        return false;
    }

    static boolean neutral(Entity e) {
        return e instanceof EntityPigZombie || e instanceof EntityEnderman /*? if >=1.10 {*/|| e instanceof EntityPolarBear/*?}*/ || e instanceof EntityWolf;
    }

    static boolean effect(EntityLivingBase e, String id, int ticks, int level, boolean particles) {
        Potion p = OldNames.effect(id);
        if (p == null) return false;
        // More than three years of playing.
        PotionEffect f = new PotionEffect(p/*? if <1.9 {*//*.id*//*?}*/, ticks < 0 ? Integer.MAX_VALUE : ticks, level, false, particles);
        if (!e.isPotionApplicable(f)) return false;
        e.addPotionEffect(f);
        return true;
    }

    static EntityRef spawnReady(WorldServer w, String type, double x, double y, double z, float yaw) {
        Entity e = EntityList.createEntityByIDFromName(OldNames.entity(type), w);
        if (e == null) return null;
        e.setLocationAndAngles(x, y, z, yaw, 0);
        AxisAlignedBB box = e.getEntityBoundingBox();
        if (!w.getCollisionBoxes(null, box).isEmpty()) return null;
        if (e instanceof EntityLiving) {
            e.setRotationYawHead(yaw);
            finish((EntityLiving) e, w, null);
            //? if <1.11 {
            /*totelumarpinades.registries.old.OnEntityList.settle(e, OldNames.entity(type));
            if (type.equals("minecraft:wither_skeleton")) ((EntityLiving) e).setItemStackToSlot(EntityEquipmentSlot.MAINHAND, new ItemStack(net.minecraft.init.Items.STONE_SWORD));
            *///?}
        }
        return !e.isDead && w.spawnEntity(e) ? new EntityImpl(e) : null;
    }

    /** Nothing in its place, not even water. */
    private static boolean fits(EntityLiving e) {
        //? if >=1.8 {
        return e.isNotColliding();
        //?} else {
        /*net.minecraft.util.math.AxisAlignedBB box = e.getEntityBoundingBox();
        return e.world.checkNoEntityCollision(box) && e.world.getCollisionBoxes(e, box).isEmpty() && !e.world.containsAnyLiquid(box);
        *///?}
    }

    private static IEntityLivingData finish(EntityLiving e, WorldServer w, IEntityLivingData group) {
        if (ForgeEventFactory.doSpecialSpawn(e, w, (float) e.posX, (float) e.posY, (float) e.posZ, null)) return group;
        return e./*? if >=1.8 {*/onInitialSpawn(w.getDifficultyForLocation(new BlockPos(e)), group)/*?} else {*//*onSpawnWithEgg(group)*//*?}*/;
    }

    /** What the game does in {@link WorldEntitySpawner} for one of the places it tries, which here cannot be asked for on its own. */
    static List<EntityRef> spawnNaturally(WorldServer w, BlockPos at) {
        List<EntityRef> born = new ArrayList<>();
        if (w.isOutsideBuildHeight(at) || !w.isAreaLoaded(at, 16) || w.getBlockState(at).isNormalCube()) return born;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int group = 0; group < 3; group++) {
            int x = at.getX(), z = at.getZ();
            Biome.SpawnListEntry who = null;
            IEntityLivingData together = null;
            for (int tries = 1 + (int) Math.ceil(Math.random() * 3); tries > 0; tries--) {
                x += w.rand.nextInt(6) - w.rand.nextInt(6);
                z += w.rand.nextInt(6) - w.rand.nextInt(6);
                p.setPos(x, at.getY(), z);
                double cx = x + 0.5, cz = z + 0.5;
                if (w.isAnyPlayerWithinRangeAt(cx, at.getY(), cz, 24) || w.getSpawnPoint().distanceSq(cx, at.getY(), cz) < 576) continue;
                if (who == null) who = w.getSpawnListEntryForTypeAt(EnumCreatureType.MONSTER, p);
                if (who == null) break;
                if (!w.canCreatureTypeSpawnHere(EnumCreatureType.MONSTER, who, p)
                        || !WorldEntitySpawner.canCreatureTypeSpawnAtLocation(/*? if >=1.8 {*/EntitySpawnPlacementRegistry.getPlacementForEntity(who.entityClass), w, p/*?} else {*//*EnumCreatureType.MONSTER, w, x, at.getY(), z*//*?}*/)) continue;
                EntityLiving e;
                try {
                    e = who.newInstance(w);
                } catch (Exception broken) {
                    org.apache.logging.log4j.LogManager.getLogger("totelumregistries").warn("Cannot make a {}", who.entityClass, broken);
                    return born;
                }
                e.setLocationAndAngles(cx, at.getY(), cz, w.rand.nextFloat() * 360, 0);
                Event.Result says = ForgeEventFactory.canEntitySpawn(e, w, (float) cx, at.getY(), (float) cz, null);
                if (says != Event.Result.ALLOW && (says != Event.Result.DEFAULT || !e.getCanSpawnHere() || !fits(e))) continue;
                together = finish(e, w, together);
                if (!fits(e) || !w.spawnEntity(e)) {
                    e.setDead();
                    continue;
                }
                born.add(new EntityImpl(e));
                if (born.size() >= ForgeEventFactory.getMaxSpawnPackSize(e)) return born;
            }
        }
        return born;
    }

    static int monsters(WorldServer w) {
        return w.countEntities(EnumCreatureType.MONSTER, true);
    }

    static int monsterLimit(WorldServer w) {
        Set<Long> chunks = new HashSet<>();
        for (EntityPlayer p : w.playerEntities) {
            if (p.isSpectator()) continue;
            int cx = (int) Math.floor(p.posX) >> 4, cz = (int) Math.floor(p.posZ) >> 4;
            for (int x = -AROUND; x <= AROUND; x++) for (int z = -AROUND; z <= AROUND; z++) chunks.add(ChunkPos.asLong(cx + x, cz + z));
        }
        return EnumCreatureType.MONSTER.getMaxNumberOfCreature() * chunks.size() / AREA;
    }

    static long playedTicks(EntityPlayerMP p) {
        return p.getStatFile().readStat(StatList.PLAY_ONE_MINUTE);
    }
}