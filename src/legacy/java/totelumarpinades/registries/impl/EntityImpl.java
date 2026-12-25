package totelumarpinades.registries.impl;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import totelumarpinades.registries.api.EntityRef;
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
        return e instanceof EntityPlayer ? "minecraft:player" : OldNames.entity(EntityList.getKey(e));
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
        return e.posY;
    }

    @Override
    public double z() {
        return e.posZ;
    }

    @Override
    public double eyeY() {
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
    public PlayerRef asPlayer() {
        return e instanceof EntityPlayer ? new PlayerImpl((EntityPlayer) e) : null;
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
        Potion p = Potion.REGISTRY.getObject(new ResourceLocation(id));
        if (living() != null && p != null) living().addPotionEffect(new PotionEffect(p, ticks, level));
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