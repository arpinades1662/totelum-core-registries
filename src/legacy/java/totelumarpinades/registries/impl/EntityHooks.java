package totelumarpinades.registries.impl;

import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
//? if <1.9 {
/*import net.minecraft.entity.SharedMonsterAttributes;
*///?}
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import totelumarpinades.registries.api.EntityEvents;

import java.util.Iterator;
import java.util.Map;
import java.util.Queue;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

public final class EntityHooks {
    /** What is left of the breath of those to whom someone has taken it, on the server. */
    private static final Map<Entity, Integer> BREATH = new WeakHashMap<>();
    /** What the listeners decided when the hit began; used when Forge lets the amount be changed. */
    private final Map<EntityLivingBase, Float> scale = new WeakHashMap<>();

    /** Those that have come in this tick. */
    private static final Queue<EntityLivingBase> NEW = new ConcurrentLinkedQueue<>();

    @SubscribeEvent
    public void onEnter(EntityJoinWorldEvent e) {
        //? if <1.12.2 {
        /*if (e.getEntity() instanceof ModCreature) ((ModCreature) e.getEntity()).arrive();
        *///?}
        if (!e.getWorld().isRemote && e.getEntity() instanceof EntityLivingBase && !(e.getEntity() instanceof EntityPlayer)) NEW.add((EntityLivingBase) e.getEntity());
    }

    static void appeared() {
        // Only those that were there: a listener can bring more.
        for (int left = NEW.size(); left > 0; left--) {
            EntityLivingBase who = NEW.poll();
            if (who != null && who.isEntityAlive()) EntityEvents.fireAppear(new EntityImpl(who));
        }
    }

    static void forget() {
        NEW.clear();
    }

    static boolean absolute(DamageSource s) {
        return s.canHarmInCreative();
    }

    static EntityEvents.Hit hit(DamageSource s) {
        // Later the breath of the dragon is magic, and the thorns are not.
        boolean magic = s == DamageSource.DRAGON_BREATH || s.isMagicDamage() && !s.getDamageType().equals("thorns");
        return new EntityEvents.Hit(EntityImpl.orNull(s.getTrueSource()), s.isFireDamage(), s.isProjectile(), magic, s != null && s == DamageSource.LIGHTNING_BOLT);
    }

    static int air(Entity e) {
        Integer left = e.world.isRemote ? null : BREATH.get(e);
        return left == null ? e.getAir() : left;
    }

    static void air(Entity e, int ticks) {
        e.setAir(ticks);
        // The creatures of this library take care of theirs.
        if (e.world.isRemote || !(e instanceof EntityLivingBase) || e instanceof ModCreature) return;
        if (ticks < 300) BREATH.put(e, ticks);
        else BREATH.remove(e);
    }

    /** Out of the water, 1.12.2 fills the breath at once; the later versions, little by little. */
    @SubscribeEvent
    public void onWorld(TickEvent.WorldTickEvent e) {
        if (e.phase != TickEvent.Phase.END || e.world.isRemote) return;
        for (Iterator<Map.Entry<Entity, Integer>> i = BREATH.entrySet().iterator(); i.hasNext(); ) {
            Map.Entry<Entity, Integer> b = i.next();
            Entity who = b.getKey();
            if (who.world != e.world) continue;
            int left = who.getAir() < 300 ? who.getAir() : Math.min(300, b.getValue() + 4);
            if (who.isDead || left == 300) {
                i.remove();
            } else {
                b.setValue(left);
                who.setAir(left);
            }
        }
    }

    @SubscribeEvent
    public void onTick(LivingEvent.LivingUpdateEvent e) {
        EntityLivingBase who = e.getEntityLiving();
        /*? if <1.11 {*//*if (who instanceof EntityPlayer) sweep(((EntityPlayer) who).inventory);*//*?}*/
        if (!who.world.isRemote && EntityEvents.ticks(EntityImpl.typeOf(who))) EntityEvents.fireTick(new EntityImpl(who));
    }

    //? if <1.11 {
    /*// Until 1.11 a stack that runs out stays in its place, with a zero, until someone takes it away.
    private static void sweep(net.minecraft.entity.player.InventoryPlayer all) {
        for (int i = 0; i < all.getSizeInventory(); i++) {
            ItemStack s = all.getStackInSlot(i);
            if (s != null && s.isEmpty()) all.setInventorySlotContents(i, ItemStack.EMPTY);
        }
    }
    *///?}

    @SubscribeEvent
    public void onAttack(LivingAttackEvent e) {
        EntityLivingBase who = e.getEntityLiving();
        // The client goes through here too, in another thread.
        if (who.world.isRemote) return;
        scale.remove(who);
        if (e.getAmount() <= 0 || !EntityEvents.hurts(EntityImpl.typeOf(who))) return;
        float left = EntityEvents.fireHurt(new EntityImpl(who), hit(e.getSource()), e.getAmount());
        if (left <= 0) e.setCanceled(true);
        else if (left != e.getAmount()) scale.put(who, left / e.getAmount());
    }

    @SubscribeEvent
    public void onHurt(LivingHurtEvent e) {
        Float by = scale.remove(e.getEntityLiving());
        if (by != null) e.setAmount(e.getAmount() * by);
        /*? if <1.9 {*//*e.setAmount(armored(e.getEntityLiving(), e.getSource(), e.getAmount()));*//*?}*/
    }

    //? if <1.9 {
    /*// Until 1.9 the armor is only what each one wears. The rest is an attribute that everybody gets here, and that counts from here.
    @SubscribeEvent
    public void onMake(net.minecraftforge.event.entity.EntityEvent.EntityConstructing e) {
        if (e.getEntity() instanceof EntityLivingBase) ((EntityLivingBase) e.getEntity()).getAttributeMap().registerAttribute(SharedMonsterAttributes.ARMOR);
    }

    // The game takes away a part in twenty-five for each point that it wears.
    private static float armored(EntityLivingBase who, DamageSource s, float amount) {
        double own = who.getEntityAttribute(SharedMonsterAttributes.ARMOR).getAttributeValue();
        int worn = who.getTotalArmorValue();
        if (own <= 0 || worn >= 20 || s.isUnblockable()) return amount;
        return (float) (amount * (25 - Math.min(20, worn + own)) / (25 - worn));
    }
    *///?}

    @SubscribeEvent
    public void onDeath(LivingDeathEvent e) {
        if (!e.getEntityLiving().world.isRemote) EntityEvents.fireDeath(new EntityImpl(e.getEntityLiving()), EntityImpl.orNull(e.getSource().getTrueSource()));
    }

    @SubscribeEvent
    public void onDrops(LivingDropsEvent e) {
        EntityLivingBase who = e.getEntityLiving();
        // The young of the animals leave nothing.
        if (who.world.isRemote || who.isChild() && !(who instanceof EntityMob) || !who.world.getGameRules().getBoolean("doMobLoot") || !EntityEvents.fireDrops(new EntityImpl(who))) return;
        // All that a player leaves was carried.
        if (!(who instanceof EntityPlayer)) e.getDrops().removeIf(i -> !carried(who, i.getItem()));
    }

    /** What it wore or had in its hands. The game drops the very same stacks; saddles and chests fall later. */
    private static boolean carried(EntityLivingBase who, ItemStack stack) {
        for (ItemStack s : who.getEquipmentAndArmor()) if (s == stack) return true;
        /*? if >=1.8 {*/IBlockState block = who instanceof EntityEnderman ? ((EntityEnderman) who).getHeldBlockState() : null;/*?}*/
        /*? if <1.8 {*//*IBlockState block = who instanceof EntityEnderman ? ((EntityEnderman) who).getCarriedBlock().getDefaultState() : null;*//*?}*/
        return block != null && stack.getItem() == Item.getItemFromBlock(block.getBlock());
    }
}
