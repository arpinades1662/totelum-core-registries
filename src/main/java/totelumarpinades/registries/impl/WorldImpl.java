package totelumarpinades.registries.impl;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import totelumarpinades.registries.api.EntityRef;
import totelumarpinades.registries.api.ItemRef;
import totelumarpinades.registries.api.WorldRef;
import totelumarpinades.registries.internal.LoadedPath;

import java.util.ArrayList;
import java.util.List;

//? if >=1.21.2 {
/*import net.minecraft.world.entity.EntitySpawnReason;
*///?}

public final class WorldImpl implements WorldRef {
    private final Level level;

    public WorldImpl(Level level) {
        this.level = level;
    }

    public static Level of(Entity e) {
        //? if >=1.20 {
        return e.level();
        //?} else {
        /*return e.level;
        *///?}
    }

    private static BlockPos pos(double x, double y, double z) {
        return new BlockPos((int) Math.floor(x), (int) Math.floor(y), (int) Math.floor(z));
    }

    @Override
    public String dimension() {
        return Ids.of(level.dimension());
    }

    @Override
    public boolean isClient() {
        return level.isClientSide();
    }

    @Override
    public EntityRef entity(int id) {
        return EntityImpl.orNull(level.getEntity(id));
    }

    @Override
    public List<EntityRef> entities(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        List<EntityRef> found = new ArrayList<>();
        for (Entity e : level.getEntities((Entity) null, new AABB(minX, minY, minZ, maxX, maxY, maxZ), e -> true)) found.add(new EntityImpl(e));
        return found;
    }

    @Override
    public EntityRef spawn(String type, double x, double y, double z, float yaw) {
        EntityType<?> t = (EntityType<?>) Ids.find("minecraft:entity_type", type);
        if (t == null || !(level instanceof ServerLevel)) return null;
        //? if >=1.21.2 {
        /*Entity e = t.create(level, EntitySpawnReason.EVENT);
        *///?} else {
        Entity e = t.create(level);
        //?}
        if (e == null) return null;
        //? if >=1.21.5 {
        /*e.snapTo(x, y, z, yaw, 0);
        *///?} else {
        e.moveTo(x, y, z, yaw, 0);
        //?}
        e.setYHeadRot(yaw);
        e.setYBodyRot(yaw);
        return level.addFreshEntity(e) ? new EntityImpl(e) : null;
    }

    @Override
    public boolean isFree(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        return level.noCollision(new AABB(minX, minY, minZ, maxX, maxY, maxZ));
    }

    @Override
    public boolean isDay() {
        //? if >=1.21.5 {
        /*return level.isBrightOutside();
        *///?} else {
        return level.isDay();
        //?}
    }

    @Override
    public boolean seesSky(double x, double y, double z) {
        return level.canSeeSky(pos(x, y, z));
    }

    @Override
    public BlockHit trace(EntityRef who, double fromX, double fromY, double fromZ, double toX, double toY, double toZ) {
        double k = LoadedPath.fraction(fromX, fromZ, toX, toZ, level::hasChunk);
        Vec3 from = new Vec3(fromX, fromY, fromZ), to = new Vec3(fromX + (toX - fromX) * k, fromY + (toY - fromY) * k, fromZ + (toZ - fromZ) * k);
        BlockHitResult hit = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity) who.raw()));
        if (hit.getType() == HitResult.Type.MISS) return null;
        Vec3 at = hit.getLocation();
        return new BlockHit(Refs.block(level, hit.getBlockPos(), level.getBlockState(hit.getBlockPos())), at.x, at.y, at.z,
                hit.getDirection().getStepX(), hit.getDirection().getStepY(), hit.getDirection().getStepZ());
    }

    @Override
    public void sound(String id, double x, double y, double z, float volume, float pitch) {
        SoundEvent sound = (SoundEvent) Ids.find("minecraft:sound_event", id);
        if (sound != null) level.playSound(null, x, y, z, sound, SoundSource.PLAYERS, volume, pitch);
    }

    @Override
    public void particles(String id, double x, double y, double z, int count, double spread, double speed) {
        Object type = Ids.find("minecraft:particle_type", id);
        if (type instanceof ParticleOptions && level instanceof ServerLevel) {
            ((ServerLevel) level).sendParticles((ParticleOptions) type, x, y, z, count, spread, spread, spread, speed);
        }
    }

    @Override
    public void drop(ItemRef stack, double x, double y, double z) {
        if (!stack.isEmpty()) level.addFreshEntity(new ItemEntity(level, x, y, z, (ItemStack) stack.raw()));
    }

    @Override
    public void experience(double x, double y, double z, int amount) {
        level.addFreshEntity(new ExperienceOrb(level, x, y, z, amount));
    }

    @Override
    public Object raw() {
        return level;
    }
}