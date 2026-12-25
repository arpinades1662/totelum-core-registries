package totelumarpinades.registries.impl;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import totelumarpinades.registries.api.EntityEvents;

import java.util.Map;
import java.util.WeakHashMap;

public final class EntityHooks {
    /** What the listeners decided when the hit began; used when Forge lets the amount be changed. */
    private final Map<EntityLivingBase, Float> scale = new WeakHashMap<>();

    @SubscribeEvent
    public void onTick(LivingEvent.LivingUpdateEvent e) {
        EntityLivingBase who = e.getEntityLiving();
        if (!who.world.isRemote && EntityEvents.ticks(EntityImpl.typeOf(who))) EntityEvents.fireTick(new EntityImpl(who));
    }

    @SubscribeEvent
    public void onAttack(LivingAttackEvent e) {
        EntityLivingBase who = e.getEntityLiving();
        scale.remove(who);
        if (who.world.isRemote || e.getAmount() <= 0 || !EntityEvents.hurts(EntityImpl.typeOf(who))) return;
        DamageSource s = e.getSource();
        float left = EntityEvents.fireHurt(new EntityImpl(who), new EntityEvents.Hit(EntityImpl.orNull(s.getTrueSource()), s.isFireDamage(), s.isProjectile(),
                s.isMagicDamage(), s == DamageSource.LIGHTNING_BOLT), e.getAmount());
        if (left <= 0) e.setCanceled(true);
        else if (left != e.getAmount()) scale.put(who, left / e.getAmount());
    }

    @SubscribeEvent
    public void onHurt(LivingHurtEvent e) {
        Float by = scale.remove(e.getEntityLiving());
        if (by != null) e.setAmount(e.getAmount() * by);
    }

    @SubscribeEvent
    public void onDeath(LivingDeathEvent e) {
        if (!e.getEntityLiving().world.isRemote) EntityEvents.fireDeath(new EntityImpl(e.getEntityLiving()), EntityImpl.orNull(e.getSource().getTrueSource()));
    }

    @SubscribeEvent
    public void onDrops(LivingDropsEvent e) {
        if (!e.getEntityLiving().world.isRemote && e.getEntityLiving().world.getGameRules().getBoolean("doMobLoot") && EntityEvents.fireDrops(new EntityImpl(e.getEntityLiving()))) e.setCanceled(true);
    }
}