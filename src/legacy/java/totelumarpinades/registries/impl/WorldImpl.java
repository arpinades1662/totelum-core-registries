package totelumarpinades.registries.impl;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import totelumarpinades.registries.api.EntityRef;
import totelumarpinades.registries.api.ItemRef;
import totelumarpinades.registries.api.WorldRef;
import totelumarpinades.registries.internal.LoadedPath;

import java.util.ArrayList;
import java.util.List;

public final class WorldImpl implements WorldRef {
    private final World world;

    public WorldImpl(World world) {
        this.world = world;
    }

    @Override
    public String dimension() {
        return Hooks.dimension(world);
    }

    @Override
    public boolean isClient() {
        return world.isRemote;
    }

    @Override
    public EntityRef entity(int id) {
        return EntityImpl.orNull(world.getEntityByID(id));
    }

    @Override
    public List<EntityRef> entities(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        List<EntityRef> found = new ArrayList<>();
        for (Entity e : world.getEntitiesWithinAABB(Entity.class, new AxisAlignedBB(minX, minY, minZ, maxX, maxY, maxZ))) found.add(new EntityImpl(e));
        return found;
    }

    @Override
    public EntityRef spawn(String type, double x, double y, double z, float yaw) {
        Entity e = world.isRemote ? null : EntityList.createEntityByIDFromName(OldNames.entity(type), world);
        if (e == null) return null;
        e.setLocationAndAngles(x, y, z, yaw, 0);
        e.setRotationYawHead(yaw);
        e.setRenderYawOffset(yaw);
        return world.spawnEntity(e) ? new EntityImpl(e) : null;
    }

    @Override
    public boolean isFree(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        return world.getCollisionBoxes(null, new AxisAlignedBB(minX, minY, minZ, maxX, maxY, maxZ)).isEmpty();
    }

    @Override
    public boolean isDay() {
        return world.isDaytime();
    }

    @Override
    public boolean seesSky(double x, double y, double z) {
        return world.canSeeSky(new BlockPos(x, y, z));
    }

    @Override
    public BlockHit trace(EntityRef who, double fromX, double fromY, double fromZ, double toX, double toY, double toZ) {
        double k = LoadedPath.fraction(fromX, fromZ, toX, toZ, (x, z) -> world.isBlockLoaded(new BlockPos(x * 16, 64, z * 16)));
        Vec3d to = new Vec3d(fromX + (toX - fromX) * k, fromY + (toY - fromY) * k, fromZ + (toZ - fromZ) * k);
        RayTraceResult hit = world.rayTraceBlocks(new Vec3d(fromX, fromY, fromZ), to, false, true, false);
        if (hit == null || hit.typeOfHit != RayTraceResult.Type.BLOCK) return null;
        return new BlockHit(Hooks.ref(world, hit.getBlockPos(), world.getBlockState(hit.getBlockPos())), hit.hitVec.x, hit.hitVec.y, hit.hitVec.z,
                hit.sideHit.getXOffset(), hit.sideHit.getYOffset(), hit.sideHit.getZOffset());
    }

    @Override
    public void sound(String id, double x, double y, double z, float volume, float pitch) {
        SoundEvent sound = SoundEvent.REGISTRY.getObject(new ResourceLocation(id));
        if (sound != null) world.playSound(null, x, y, z, sound, SoundCategory.PLAYERS, volume, pitch);
    }

    @Override
    public void particles(String id, double x, double y, double z, int count, double spread, double speed) {
        EnumParticleTypes type = EnumParticleTypes.getByName(OldNames.particle(id));
        if (type != null && world instanceof WorldServer) ((WorldServer) world).spawnParticle(type, x, y, z, count, spread, spread, spread, speed);
    }

    @Override
    public void drop(ItemRef stack, double x, double y, double z) {
        if (!stack.isEmpty()) world.spawnEntity(new EntityItem(world, x, y, z, (ItemStack) stack.raw()));
    }

    @Override
    public void experience(double x, double y, double z, int amount) {
        world.spawnEntity(new EntityXPOrb(world, x, y, z, amount));
    }

    @Override
    public Object raw() {
        return world;
    }
}