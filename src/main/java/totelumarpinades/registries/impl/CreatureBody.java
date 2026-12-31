package totelumarpinades.registries.impl;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import totelumarpinades.registries.api.CreatureMind;
import totelumarpinades.registries.api.CreatureRef;
import totelumarpinades.registries.api.EntityRef;
import totelumarpinades.registries.api.ItemRef;
import totelumarpinades.registries.api.PlayerRef;
import totelumarpinades.registries.api.WorldRef;
import totelumarpinades.registries.internal.LoadedPath;

import java.util.Set;
import java.util.UUID;

/** What a mind sees of its {@link ModCreature}. */
final class CreatureBody implements CreatureRef {
    private final ModCreature e;
    private final EntityImpl basic;

    CreatureBody(ModCreature e) {
        this.e = e;
        this.basic = new EntityImpl(e);
    }

    @Override public int slot(int n) { return e.slot(n); }
    @Override public void slot(int n, int value) { e.slot(n, value); }
    @Override public int ticks() { return e.tickCount; }
    @Override public boolean onGround() { return EntityImpl.grounded(e); }
    @Override public boolean inWater() { return e.isInWater(); }
    @Override public boolean blocked() { return e.stopped; }
    @Override public double motionX() { return e.getDeltaMovement().x; }
    @Override public double motionY() { return e.getDeltaMovement().y; }
    @Override public double motionZ() { return e.getDeltaMovement().z; }
    @Override public void drive(float heading, double speed, double climb) { e.order(heading, speed, climb); }
    @Override public void ghost(boolean on) { e.noPhysics = on; }
    @Override public boolean ghost() { return e.noPhysics; }
    @Override public void jump(double height) { e.jump(height); }
    @Override public void push(double x, double y, double z) { e.shove(x, y, z); }

    @Override
    public void turn(float yaw) {
        //? if >=1.17 {
        e.setYRot(yaw);
        //?} else {
        /*e.yRot = yaw;
        *///?}
        e.setYBodyRot(yaw);
    }

    @Override
    public void look(float yaw, float pitch) {
        e.setYHeadRot(yaw);
        //? if >=1.17 {
        e.setXRot(pitch);
        //?} else {
        /*e.xRot = pitch;
        *///?}
    }

    @Override public double[] path(double x, double y, double z, float range) { return e.path(x, y, z, range); }

    @Override
    public boolean canSee(EntityRef other) {
        // Without loading what is in between.
        if (LoadedPath.fraction(e.getX(), e.getZ(), other.x(), other.z(), new WorldImpl(WorldImpl.of(e))::ready) < 1) return false;
        //? if >=1.17 {
        return e.getSensing().hasLineOfSight((Entity) other.raw());
        //?} else {
        /*return e.getSensing().canSee((Entity) other.raw());
        *///?}
    }

    @Override
    public boolean strike(EntityRef other, float times) {
        return other.hurt(this, Damage.ATTACK, (float) e.getAttribute(Attributes.ATTACK_DAMAGE).getValue() * times);
    }

    @Override public void resize(float scale) { e.resize(scale); }
    @Override public float size() { return e.size(); }

    @Override
    public void sound(String id, float volume, float pitch) {
        SoundEvent sound = (SoundEvent) Ids.find("minecraft:sound_event", id);
        if (sound != null) WorldImpl.of(e).playSound(null, e, sound, SoundSource.NEUTRAL, volume, pitch);
    }

    @Override public CreatureMind mind() { return e.mind(); }

    // ------------------------------------------------- as any other entity

    @Override public String type() { return basic.type(); }
    @Override public int id() { return basic.id(); }
    @Override public UUID uuid() { return basic.uuid(); }
    @Override public WorldRef world() { return basic.world(); }
    @Override public double x() { return basic.x(); }
    @Override public double y() { return basic.y(); }
    @Override public double z() { return basic.z(); }
    @Override public double eyeY() { return basic.eyeY(); }
    @Override public float yaw() { return basic.yaw(); }
    @Override public float pitch() { return basic.pitch(); }
    @Override public double[] box() { return basic.box(); }
    @Override public boolean isAlive() { return basic.isAlive(); }
    @Override public boolean isLiving() { return true; }
    @Override public boolean isSprinting() { return basic.isSprinting(); }
    @Override public boolean isMonster() { return false; }
    @Override public boolean isAnimal() { return true; }
    @Override public boolean isSneaking() { return false; }
    @Override public PlayerRef asPlayer() { return null; }
    @Override public ItemRef stack() { return null; }
    @Override public float health() { return basic.health(); }
    @Override public float maxHealth() { return basic.maxHealth(); }
    @Override public void setHealth(float health) { basic.setHealth(health); }
    @Override public void setAttribute(Attribute attribute, double value) { basic.setAttribute(attribute, value); }
    @Override public Set<String> tags() { return basic.tags(); }
    @Override public void addTag(String tag) { basic.addTag(tag); }
    @Override public void removeTag(String tag) { basic.removeTag(tag); }
    @Override public String customName() { return basic.customName(); }
    @Override public void setCustomName(String name) { basic.setCustomName(name); }
    @Override public EntityRef target() { return basic.target(); }
    @Override public boolean isPlayerCreated() { return false; }
    @Override public void setPlayerCreated(boolean value) { }
    @Override public boolean hurt(EntityRef attacker, Damage kind, float amount) { return basic.hurt(attacker, kind, amount); }
    @Override public void setOnFire(int seconds) { basic.setOnFire(seconds); }
    @Override public void addEffect(String id, int ticks, int level) { basic.addEffect(id, ticks, level); }
    @Override public void hold(double x, double y, double z) { basic.hold(x, y, z); }
    @Override public int air() { return basic.air(); }
    @Override public void setAir(int ticks) { basic.setAir(ticks); }
    @Override public void remove() { basic.remove(); }
    @Override public Object raw() { return e; }

    @Override
    public boolean equals(Object o) {
        return o instanceof EntityRef && ((EntityRef) o).raw() == e;
    }

    @Override
    public int hashCode() {
        return e.getId();
    }
}
