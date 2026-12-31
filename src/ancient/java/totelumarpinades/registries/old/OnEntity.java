//? if <1.9.4 {
package totelumarpinades.registries.old;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;
//? if <1.8 {
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.AxisAlignedBB;
//?}
import net.minecraftforge.fml.relauncher.ReflectionHelper;
import java.util.Set;
import java.util.TreeSet;

public final class OnEntity {
    private OnEntity() {
    }

    public static String getCachedUniqueIdString(Entity e) {
        return e.getUniqueID().toString();
    }

    //? if <1.9 {
    private static final String TAGS = "TotelumTags";

    public static void setEntityInvulnerable(Entity e, boolean value) {
        ReflectionHelper.setPrivateValue(Entity.class, e, value, "field_83001_bt", "invulnerable");
    }

    //? if <1.8.8 {
    public static void setRenderYawOffset(Entity e, float yaw) {
        if (e instanceof EntityLivingBase) ((EntityLivingBase) e).renderYawOffset = yaw;
    }
    //?}

    public static boolean isGlowing(Entity e) {
        return false;
    }

    public static boolean isBeingRidden(Entity e) {
        return e.riddenByEntity != null;
    }

    private static Entity lowest(Entity e) {
        while (e.ridingEntity != null) e = e.ridingEntity;
        return e;
    }

    public static boolean isRidingSameEntity(Entity e, Entity other) {
        return lowest(e) == lowest(other);
    }

    public static void dismountRidingEntity(Entity e) {
        e.mountEntity(null);
    }

    public static double getRenderDistanceWeight() {
        return 1;
    }

    // Forge keeps with each entity what the mods say of it.
    @SuppressWarnings("unchecked")
    public static Set<String> getTags(Entity e) {
        return new TreeSet<String>(e.getEntityData().getCompoundTag(TAGS).getKeySet());
    }

    public static boolean addTag(Entity e, String tag) {
        NBTTagCompound all = e.getEntityData().getCompoundTag(TAGS);
        if (all.hasKey(tag)) return false;
        all.setBoolean(tag, true);
        e.getEntityData().setTag(TAGS, all);
        return true;
    }

    public static boolean removeTag(Entity e, String tag) {
        NBTTagCompound all = e.getEntityData().getCompoundTag(TAGS);
        if (!all.hasKey(tag)) return false;
        all.removeTag(tag);
        return true;
    }
    //?}

    //? if <1.8 {
    // Its box is always the same one, with other numbers.
    public static void setEntityBoundingBox(Entity e, AxisAlignedBB box) {
        e.boundingBox.setBB(box);
    }

    // Only the living ones could have a name.
    public static boolean hasCustomName(Entity e) {
        return e instanceof EntityLiving && ((EntityLiving) e).hasCustomNameTag();
    }

    public static String getCustomNameTag(Entity e) {
        return e instanceof EntityLiving ? ((EntityLiving) e).getCustomNameTag() : "";
    }

    public static void setCustomNameTag(Entity e, String name) {
        if (e instanceof EntityLiving) ((EntityLiving) e).setCustomNameTag(name);
    }

    public static boolean isEntityInvulnerable(Entity e, DamageSource to) {
        return e.isEntityInvulnerable() && !to.canHarmInCreative();
    }

    // Only the clients had it.
    public static void setRotationYawHead(Entity e, float yaw) {
        if (e instanceof EntityLivingBase) ((EntityLivingBase) e).rotationYawHead = yaw;
    }

    /** As the game does it when it finds that something has just got wet. */
    public static void doWaterSplashEffect(Entity e) {
        double fast = Math.min(1, Math.sqrt((e.motionX * e.motionX + e.motionZ * e.motionZ) * 0.2 + e.motionY * e.motionY) * 0.2);
        java.util.Random r = e.world.rand;
        e.playSound("game.neutral.swim.splash", (float) fast, 1 + (r.nextFloat() - r.nextFloat()) * 0.4f);
        double top = Math.floor(e.boundingBox.minY) + 1;
        for (int i = 0; i < 1 + e.width * 20; i++) {
            for (String what : new String[]{"bubble", "splash"}) {
                double x = e.posX + (r.nextFloat() * 2 - 1) * e.width, z = e.posZ + (r.nextFloat() * 2 - 1) * e.width;
                e.world.spawnParticle(what, x, top, z, e.motionX, e.motionY - (what.equals("bubble") ? r.nextFloat() * 0.2 : 0), e.motionZ);
            }
        }
    }
    //?}
}
//?}
