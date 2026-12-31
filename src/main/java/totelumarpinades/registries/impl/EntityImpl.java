package totelumarpinades.registries.impl;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import totelumarpinades.registries.api.EntityRef;
import totelumarpinades.registries.api.ItemRef;
import totelumarpinades.registries.api.PlayerRef;
import totelumarpinades.registries.api.WorldRef;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

//? if >=1.21.11 {
/*import net.minecraft.world.entity.animal.golem.IronGolem;
*///?} else {
import net.minecraft.world.entity.animal.IronGolem;
//?}
//? if >=1.20.5 {
/*import net.minecraft.core.registries.BuiltInRegistries;
*///?}
//? if <1.19 {
/*import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
*///?}
//? if >=1.21.2 {
/*import net.minecraft.server.level.ServerLevel;
*///?}

public final class EntityImpl implements EntityRef {
    private final Entity e;

    public EntityImpl(Entity entity) {
        this.e = entity;
    }

    static EntityRef orNull(Entity entity) {
        return entity == null ? null : new EntityImpl(entity);
    }

    private LivingEntity living() {
        return e instanceof LivingEntity ? (LivingEntity) e : null;
    }

    @Override
    public String type() {
        return Ids.ofEntity(e.getType());
    }

    @Override
    public int id() {
        return e.getId();
    }

    @Override
    public UUID uuid() {
        return e.getUUID();
    }

    @Override
    public WorldRef world() {
        return new WorldImpl(WorldImpl.of(e));
    }

    @Override
    public double x() {
        return e.getX();
    }

    @Override
    public double y() {
        return e.getY();
    }

    @Override
    public double z() {
        return e.getZ();
    }

    @Override
    public double eyeY() {
        //? if >=1.15 {
        return e.getEyeY();
        //?} else {
        /*return e.y + e.getEyeHeight();
        *///?}
    }

    @Override
    public float yaw() {
        //? if >=1.17 {
        return e.getYRot();
        //?} else {
        /*return e.yRot;
        *///?}
    }

    @Override
    public float pitch() {
        return pitch(e);
    }

    public static float pitch(Entity e) {
        //? if >=1.17 {
        return e.getXRot();
        //?} else {
        /*return e.xRot;
        *///?}
    }

    public static boolean grounded(Entity e) {
        //? if >=1.20 {
        return e.onGround();
        //?} elif >=1.16 {
        /*return e.isOnGround();
        *///?} else {
        /*return e.onGround;
        *///?}
    }

    @Override
    public double[] box() {
        AABB b = e.getBoundingBox();
        return new double[]{b.minX, b.minY, b.minZ, b.maxX, b.maxY, b.maxZ};
    }

    @Override
    public boolean isAlive() {
        return e.isAlive();
    }

    @Override
    public boolean isSprinting() {
        return e.isSprinting();
    }

    @Override
    public boolean isLiving() {
        return e instanceof LivingEntity;
    }

    @Override
    public boolean isMonster() {
        return e instanceof Enemy;
    }

    @Override
    public boolean isAnimal() {
        //? if >=1.14 {
        return e.getType().getCategory() == MobCategory.CREATURE;
        //?} else {
        /*return e instanceof net.minecraft.world.entity.animal.Animal || e instanceof ModCreature && ((ModCreature) e).spec().medium() != totelumarpinades.registries.api.CreatureSpec.Medium.WATER;
        *///?}
    }

    @Override
    public boolean isSneaking() {
        return e.isShiftKeyDown();
    }

    @Override
    public PlayerRef asPlayer() {
        return e instanceof Player ? new PlayerImpl((Player) e) : null;
    }

    @Override
    public ItemRef stack() {
        return e instanceof ItemEntity ? new ItemImpl(((ItemEntity) e).getItem()) : null;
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
        if (living() == null) return;
        AttributeInstance a = find(attribute);
        if (a != null) a.setBaseValue(value);
    }

    private AttributeInstance find(Attribute attribute) {
        switch (attribute) {
            case MAX_HEALTH: return living().getAttribute(Attributes.MAX_HEALTH);
            case ATTACK_DAMAGE: return living().getAttribute(Attributes.ATTACK_DAMAGE);
            case MOVEMENT_SPEED: return living().getAttribute(Attributes.MOVEMENT_SPEED);
            case ARMOR: return living().getAttribute(Attributes.ARMOR);
            default: return living().getAttribute(Attributes.KNOCKBACK_RESISTANCE);
        }
    }

    @Override
    public Set<String> tags() {
        //? if >=26.1 {
        /*return new HashSet<>(e.entityTags());
        *///?} else {
        return new HashSet<>(e.getTags());
        //?}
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
        return e.getCustomName() == null ? "" : e.getCustomName().getString();
    }

    @Override
    public void setCustomName(String name) {
        e.setCustomName(name.isEmpty() ? null : Texts.plain(name));
    }

    @Override
    public EntityRef target() {
        return e instanceof Mob ? orNull(((Mob) e).getTarget()) : null;
    }

    @Override
    public boolean isPlayerCreated() {
        return e instanceof IronGolem && ((IronGolem) e).isPlayerCreated();
    }

    @Override
    public void setPlayerCreated(boolean value) {
        if (e instanceof IronGolem) ((IronGolem) e).setPlayerCreated(value);
    }

    @Override
    public boolean hurt(EntityRef attacker, Damage kind, float amount) {
        //? if >=26.3 {
        /*if (kind == Damage.BULLET && living() != null) living().damageCooldownTime = 0;
        *///?} else {
        if (kind == Damage.BULLET) e.invulnerableTime = 0;
        //?}
        DamageSource source = source(attacker == null ? null : (Entity) attacker.raw(), kind);
        //? if <1.19 {
        /*// The dragon only takes damage through one of its parts.
        if (e instanceof EnderDragon) return ((EnderDragon) e).hurt(((EnderDragon) e).getSubEntities()[2], source, amount);
        *///?}
        //? if >=1.21.2 {
        /*return e.hurtServer((ServerLevel) WorldImpl.of(e), source, amount);
        *///?} else {
        return e.hurt(source, amount);
        //?}
    }

    private DamageSource source(Entity attacker, Damage kind) {
        //? if >=1.19.4 {
        if (kind == Damage.MAGIC) return attacker == null ? e.damageSources().magic() : e.damageSources().indirectMagic(attacker, attacker);
        if (attacker instanceof Player) return e.damageSources().playerAttack((Player) attacker);
        if (attacker instanceof LivingEntity) return e.damageSources().mobAttack((LivingEntity) attacker);
        return e.damageSources().generic();
        //?} else {
        /*if (kind == Damage.MAGIC) return attacker == null ? DamageSource.MAGIC : DamageSource.indirectMagic(attacker, attacker);
        if (attacker instanceof Player) return DamageSource.playerAttack((Player) attacker);
        if (attacker instanceof LivingEntity) return DamageSource.mobAttack((LivingEntity) attacker);
        return DamageSource.GENERIC;
        *///?}
    }

    @Override
    public void setOnFire(int seconds) {
        //? if >=1.20.5 {
        /*e.igniteForSeconds(seconds);
        *///?} else {
        e.setSecondsOnFire(seconds);
        //?}
    }

    @Override
    public void addEffect(String id, int ticks, int level) {
        MobEffect effect = (MobEffect) Ids.find("minecraft:mob_effect", id);
        if (living() == null || effect == null) return;
        //? if >=1.20.5 {
        /*living().addEffect(new MobEffectInstance(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(effect), ticks, level));
        *///?} else {
        living().addEffect(new MobEffectInstance(effect, ticks, level));
        //?}
    }

    /** With a number that is not one, whatever it touched would be lost: the game could not save it. */
    static boolean real(double x, double y, double z) {
        return Double.isFinite(x) && Double.isFinite(y) && Double.isFinite(z);
    }

    @Override
    public void hold(double x, double y, double z) {
        if (!real(x, y, z)) return;
        if (e.isPassenger()) e.stopRiding();
        e.fallDistance = 0;
        if (e instanceof ModCreature) {
            ((ModCreature) e).held(x, y, z);
        } else if (e instanceof Player) {
            // Its own computer moves it: from here it can only be pulled.
            Vec3 way = new Vec3(x - e.getX(), y - e.getY(), z - e.getZ());
            double far = way.length();
            e.setDeltaMovement(far > 0.6 ? way.scale(0.6 / far) : way);
            tell();
        } else {
            e.setPos(x, y, z);
            e.setDeltaMovement(Vec3.ZERO);
        }
    }

    @Override
    public void push(double x, double y, double z) {
        if (!real(x, y, z)) return;
        e.setDeltaMovement(e.getDeltaMovement().add(x / 20, y / 20, z / 20));
        tell();
    }

    /** So that the clients, and the player who is pushed, find out. */
    private void tell() {
        //? if >=26.3 {
        /*e.syncVelocity = true;
        *///?} else {
        e.hurtMarked = true;
        //?}
    }

    @Override
    public int air() {
        return e.getAirSupply();
    }

    @Override
    public void setAir(int ticks) {
        e.setAirSupply(ticks);
    }

    @Override
    public double attribute(Attribute a) {
        AttributeInstance i = living() == null ? null : living().getAttribute(Fighting.attribute(a));
        return i == null ? 0 : i.getValue();
    }

    @Override
    public double baseAttribute(Attribute a) {
        AttributeInstance i = living() == null ? null : living().getAttribute(Fighting.attribute(a));
        return i == null ? 0 : i.getBaseValue();
    }

    @Override
    public double bareAttribute(Attribute a) {
        return living() == null ? 0 : Fighting.bare(living(), a);
    }

    @Override
    public void modify(Attribute a, String id, boolean times, double amount) {
        if (living() != null) Fighting.modify(living(), a, id, times, amount);
    }

    @Override
    public ItemRef gear(totelumarpinades.registries.api.GearSlot slot) {
        return new ItemImpl(living() == null ? net.minecraft.world.item.ItemStack.EMPTY : living().getItemBySlot(Fighting.slot(slot)));
    }

    @Override
    public void setGear(totelumarpinades.registries.api.GearSlot slot, ItemRef stack, float chance) {
        if (e instanceof Mob) Fighting.setGear((Mob) e, slot, (net.minecraft.world.item.ItemStack) stack.raw(), chance);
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
        //? if >=1.16 {
        return e instanceof net.minecraft.world.entity.NeutralMob;
        //?} else {
        /*// Those that only fight when someone looks for it: the game did not yet have a name for them.
        //? if >=1.15 {
        if (e instanceof net.minecraft.world.entity.animal.Bee) return true;
        //?}
        return e instanceof net.minecraft.world.entity.monster.PigZombie || e instanceof net.minecraft.world.entity.monster.EnderMan || e instanceof net.minecraft.world.entity.animal.Wolf
                || e instanceof IronGolem || e instanceof net.minecraft.world.entity.animal.PolarBear;
        *///?}
    }

    @Override
    public boolean isIn(String tag) {
        return Fighting.typeIn(e, tag);
    }

    @Override
    public boolean addEffect(String id, int ticks, int level, boolean particles) {
        return living() != null && Fighting.effect(living(), id, ticks, level, particles);
    }

    @Override
    public void setTarget(EntityRef target) {
        if (e instanceof Mob) ((Mob) e).setTarget(target == null ? null : (LivingEntity) target.raw());
    }

    @Override
    public void wake() {
        if (e instanceof Player && ((Player) e).isSleeping()) ((Player) e).stopSleepInBed(true, true/*? if <1.15 {*//*, false*//*?}*/);
    }

    @Override
    public void remove() {
        //? if >=1.17 {
        e.discard();
        //?} else {
        /*e.remove();
        *///?}
    }

    @Override
    public Object raw() {
        return e;
    }
}