package totelumarpinades.registries.impl;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import totelumarpinades.registries.api.EntityEvents;

//? if >=1.19.4 {
import net.minecraft.tags.DamageTypeTags;
//?}
//? if >=1.21.11 {
/*import net.minecraft.world.level.gamerules.GameRules;
*///?} else {
import net.minecraft.world.level.GameRules;
//?}

/** Called from LivingEntityMixin and ServerPlayerMixin. */
public final class EntityHooks {
    private EntityHooks() {
    }

    private static boolean onServer(LivingEntity e) {
        return !WorldImpl.of(e).isClientSide();
    }

    /** Those that have come in this tick. */
    private static final java.util.Queue<LivingEntity> NEW = new java.util.concurrent.ConcurrentLinkedQueue<>();

    public static void joined(net.minecraft.world.entity.Entity e) {
        //? if <1.16 {
        /*// There are no fireproof items yet: the void still destroys it.
        if (e instanceof net.minecraft.world.entity.item.ItemEntity && !e.level.isClientSide() && ModItem.fireproof(((net.minecraft.world.entity.item.ItemEntity) e).getItem().getItem())) e.setInvulnerable(true);
        *///?}
        if (e instanceof LivingEntity && !(e instanceof net.minecraft.world.entity.player.Player) && onServer((LivingEntity) e)) NEW.add((LivingEntity) e);
    }

    static void appeared() {
        // Only those that were there: a listener can bring more.
        for (int left = NEW.size(); left > 0; left--) {
            LivingEntity e = NEW.poll();
            if (e != null && e.isAlive()) EntityEvents.fireAppear(new EntityImpl(e));
        }
    }

    static void forget() {
        NEW.clear();
    }

    public static void tick(LivingEntity e) {
        if (onServer(e) && EntityEvents.ticks(Ids.ofEntity(e.getType()))) EntityEvents.fireTick(new EntityImpl(e));
    }

    public static float hurt(LivingEntity e, DamageSource s, float amount) {
        if (amount <= 0 || !onServer(e) || !EntityEvents.hurts(Ids.ofEntity(e.getType()))) return amount;
        return EntityEvents.fireHurt(new EntityImpl(e), hit(s), amount);
    }

    static boolean absolute(DamageSource s) {
        //? if >=1.19.4 {
        return s.is(DamageTypeTags.BYPASSES_INVULNERABILITY);
        //?} else {
        /*return s.isBypassInvul();
        *///?}
    }

    static EntityEvents.Hit hit(DamageSource s) {
        String id = s.getMsgId();
        boolean magic = id.equals("magic") || id.equals("indirectMagic") || id.equals("sonic_boom") || id.equals("dragonBreath");
        //? if >=1.19.4 {
        boolean fire = s.is(DamageTypeTags.IS_FIRE), projectile = s.is(DamageTypeTags.IS_PROJECTILE);
        //?} else {
        /*boolean fire = s.isFire(), projectile = s.isProjectile();
        *///?}
        return new EntityEvents.Hit(EntityImpl.orNull(s.getEntity()), fire, projectile, magic, id.equals("lightningBolt"));
    }

    public static void die(LivingEntity e, DamageSource s) {
        if (onServer(e)) EntityEvents.fireDeath(new EntityImpl(e), EntityImpl.orNull(s.getEntity()));
    }

    public static boolean drops(LivingEntity e) {
        return onServer(e) && dropsAllowed((ServerLevel) WorldImpl.of(e)) && EntityEvents.fireDrops(new EntityImpl(e));
    }

    private static boolean dropsAllowed(ServerLevel level) {
        //? if >=1.21.11 {
        /*return level.getGameRules().get(GameRules.MOB_DROPS);
        *///?} else {
        return level.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT);
        //?}
    }
}