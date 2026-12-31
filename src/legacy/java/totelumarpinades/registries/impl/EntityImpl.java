package totelumarpinades.registries.impl;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.Vec3d;
import totelumarpinades.registries.api.EntityRef;
import totelumarpinades.registries.api.GearSlot;
import totelumarpinades.registries.api.ItemRef;
import totelumarpinades.registries.api.PlayerRef;
import totelumarpinades.registries.api.WorldRef;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class EntityImpl implements EntityRef {
    private final Entity e;

    public EntityImpl(Entity entity) {
        this.e = entity;
    }

    static EntityRef orNull(Entity entity) {
        return entity == null ? null : new EntityImpl(entity);
    }

    static String typeOf(Entity e) {
        return e instanceof EntityPlayer ? "minecraft:player" : OldNames.entity(e);
    }

    private EntityLivingBase living() {
        return e instanceof EntityLivingBase ? (EntityLivingBase) e : null;
    }

    @Override
    public String type() {
        return typeOf(e);
    }

    @Override
    public int id() {
        return e.getEntityId();
    }

    @Override
    public UUID uuid() {
        return e.getUniqueID();
    }

    @Override
    public WorldRef world() {
        return new WorldImpl(e.world);
    }

    @Override
    public double x() {
        return e.posX;
    }

    @Override
    public double y() {
        // The player of this computer was where its eyes are.
        return e.posY/*? if <1.8 {*//* - e.yOffset*//*?}*/;
    }

    @Override
    public double z() {
        return e.posZ;
    }

    @Override
    public double eyeY() {
        /*? if <1.8 {*//*if (e instanceof EntityPlayer && e.world.isRemote) return y() + (e.isSneaking() ? 1.54 : 1.62);*//*?}*/
        return e.posY + e.getEyeHeight();
    }

    @Override
    public float yaw() {
        return e.rotationYaw;
    }

    @Override
    public float pitch() {
        return e.rotationPitch;
    }

    @Override
    public double[] box() {
        AxisAlignedBB b = e.getEntityBoundingBox();
        return new double[]{b.minX, b.minY, b.minZ, b.maxX, b.maxY, b.maxZ};
    }

    @Override
    public boolean isAlive() {
        return e.isEntityAlive();
    }

    @Override
    public boolean isSprinting() {
        return e.isSprinting();
    }

    @Override
    public boolean isLiving() {
        return e instanceof EntityLivingBase;
    }

    @Override
    public boolean isMonster() {
        return e instanceof IMob;
    }

    @Override
    public boolean isAnimal() {
        return e.isCreatureType(EnumCreatureType.CREATURE, false);
    }

    @Override
    public boolean isSneaking() {
        return e.isSneaking();
    }

    @Override
    public PlayerRef asPlayer() {
        return e instanceof EntityPlayer ? new PlayerImpl((EntityPlayer) e) : null;
    }

    @Override
    public ItemRef stack() {
        return e instanceof EntityItem ? new ItemImpl(((EntityItem) e).getItem()) : null;
    }

    @Override
    public float health() {
        return living() == null ? 0 : living().getHealth();
    }

    @Override
    public float maxHealth() {
        return living() == null ? 0 : living().getMaxHealth();
    }

    @Override
    public void setHealth(float health) {
        if (living() != null) living().setHealth(health);
    }

    @Override
    public void setAttribute(Attribute attribute, double value) {
        IAttributeInstance a = living() == null ? null : living().getEntityAttribute(find(attribute));
        if (a != null) a.setBaseValue(value);
    }

    private static IAttribute find(Attribute attribute) {
        switch (attribute) {
            case MAX_HEALTH: return SharedMonsterAttributes.MAX_HEALTH;
            case ATTACK_DAMAGE: return SharedMonsterAttributes.ATTACK_DAMAGE;
            case MOVEMENT_SPEED: return SharedMonsterAttributes.MOVEMENT_SPEED;
            case ARMOR: return SharedMonsterAttributes.ARMOR;
            case ARMOR_TOUGHNESS: return SharedMonsterAttributes.ARMOR_TOUGHNESS;
            case FOLLOW_RANGE: return SharedMonsterAttributes.FOLLOW_RANGE;
            default: return SharedMonsterAttributes.KNOCKBACK_RESISTANCE;
        }
    }

    @Override
    public Set<String> tags() {
        return new HashSet<>(e.getTags());
    }

    @Override
    public void addTag(String tag) {
        e.addTag(tag);
    }

    @Override
    public void removeTag(String tag) {
        e.removeTag(tag);
    }

    @Override
    public String customName() {
        return e.getCustomNameTag();
    }

    @Override
    public void setCustomName(String name) {
        e.setCustomNameTag(name);
    }

    @Override
    public EntityRef target() {
        return e instanceof EntityLiving ? orNull(((EntityLiving) e).getAttackTarget()) : null;
    }

    @Override
    public boolean isPlayerCreated() {
        return e instanceof EntityIronGolem && ((EntityIronGolem) e).isPlayerCreated();
    }

    @Override
    public void setPlayerCreated(boolean value) {
        if (e instanceof EntityIronGolem) ((EntityIronGolem) e).setPlayerCreated(value);
    }

    @Override
    public boolean hurt(EntityRef attacker, Damage kind, float amount) {
        if (kind == Damage.BULLET) e.hurtResistantTime = 0;
        DamageSource source = source(attacker == null ? null : (Entity) attacker.raw(), kind);
        // The dragon only takes damage through one of its parts.
        if (e instanceof EntityDragon) return ((EntityDragon) e).attackEntityFromPart(((EntityDragon) e).dragonPartBody, source, amount);
        return e.attackEntityFrom(source, amount);
    }

    private static DamageSource source(Entity attacker, Damage kind) {
        if (kind == Damage.MAGIC) return attacker == null ? DamageSource.MAGIC : DamageSource.causeIndirectMagicDamage(attacker, attacker);
        if (attacker instanceof EntityPlayer) return DamageSource.causePlayerDamage((EntityPlayer) attacker);
        if (attacker instanceof EntityLivingBase) return DamageSource.causeMobDamage((EntityLivingBase) attacker);
        return DamageSource.GENERIC;
    }

    @Override
    public void setOnFire(int seconds) {
        e.setFire(seconds);
    }

    @Override
    public void addEffect(String id, int ticks, int level) {
        Potion p = OldNames.effect(id);
        if (living() != null && p != null) living().addPotionEffect(new PotionEffect(p/*? if <1.9 {*//*.id*//*?}*/, ticks, level));
    }

    /** With a number that is not one, whatever it touched would be lost: the game could not save it. */
    static boolean real(double x, double y, double z) {
        return Double.isFinite(x) && Double.isFinite(y) && Double.isFinite(z);
    }

    @Override
    public void hold(double x, double y, double z) {
        if (!real(x, y, z)) return;
        if (e.isRiding()) e.dismountRidingEntity();
        e.fallDistance = 0;
        if (e instanceof ModCreature) {
            ((ModCreature) e).held(x, y, z);
        } else if (e instanceof EntityPlayer) {
            // Its own computer moves it: from here it can only be pulled.
            Vec3d way = new Vec3d(x - e.posX, y - e.posY, z - e.posZ);
            double k = 0.6 / Math.max(0.6, way.length());
            e.motionX = way.x * k;
            e.motionY = way.y * k;
            e.motionZ = way.z * k;
            e.velocityChanged = true;
        } else {
            e.setPosition(x, y, z);
            e.motionX = e.motionY = e.motionZ = 0;
        }
    }

    @Override
    public void push(double x, double y, double z) {
        if (!real(x, y, z)) return;
        e.addVelocity(x / 20, y / 20, z / 20);
        // So that the clients, and the player who is pushed, find out.
        e.velocityChanged = true;
    }

    @Override
    public int air() {
        return EntityHooks.air(e);
    }

    @Override
    public void setAir(int ticks) {
        EntityHooks.air(e, ticks);
    }

    @Override
    public double attribute(Attribute a) {
        IAttributeInstance i = living() == null ? null : living().getEntityAttribute(find(a));
        // What it wears was not in the attribute yet.
        return i == null ? 0 : i.getAttributeValue()/*? if <1.9 {*//* + (a == Attribute.ARMOR ? living().getTotalArmorValue() : 0)*//*?}*/;
    }

    @Override
    public double baseAttribute(Attribute a) {
        IAttributeInstance i = living() == null ? null : living().getEntityAttribute(find(a));
        return i == null ? 0 : i.getBaseValue();
    }

    @Override
    public double bareAttribute(Attribute a) {
        return living() == null ? 0 : Fighting.bare(living(), find(a));
    }

    @Override
    public void modify(Attribute a, String id, boolean times, double amount) {
        if (living() != null) Fighting.modify(living(), find(a), id, times, amount);
    }

    @Override
    public ItemRef gear(GearSlot slot) {
        return new ItemImpl(living() == null ? ItemStack.EMPTY : living().getItemStackFromSlot(Fighting.slot(slot)));
    }

    @Override
    public void setGear(GearSlot slot, ItemRef stack, float chance) {
        if (!(e instanceof EntityLiving)) return;
        ((EntityLiving) e).setItemStackToSlot(Fighting.slot(slot), (ItemStack) stack.raw());
        ((EntityLiving) e).setDropChance(Fighting.slot(slot), chance);
    }

    @Override
    public Arms arms() {
        return living() == null ? Arms.NONE : Fighting.arms(living());
    }

    @Override
    public boolean showsArmor() {
        return living() != null && Fighting.showsArmor(living());
    }

    @Override
    public boolean isNeutral() {
        return Fighting.neutral(e);
    }

    @Override
    public boolean addEffect(String id, int ticks, int level, boolean particles) {
        return living() != null && Fighting.effect(living(), id, ticks, level, particles);
    }

    @Override
    public void setTarget(EntityRef target) {
        if (e instanceof EntityLiving) ((EntityLiving) e).setAttackTarget(target == null ? null : (EntityLivingBase) target.raw());
    }

    @Override
    public void wake() {
        if (e instanceof EntityPlayer && ((EntityPlayer) e).isPlayerSleeping()) ((EntityPlayer) e).wakeUpPlayer(true, true, false);
    }

    @Override
    public void remove() {
        e.setDead();
    }

    @Override
    public Object raw() {
        return e;
    }
}