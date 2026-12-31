package totelumarpinades.registries.impl;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.levelgen.Heightmap;
//? if >=1.16 {
import net.minecraft.world.level.storage.LevelResource;
//?}
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import totelumarpinades.registries.api.BlockRef;
import totelumarpinades.registries.api.EntityRef;
import totelumarpinades.registries.api.ItemRef;
import totelumarpinades.registries.api.PlayerRef;
import totelumarpinades.registries.api.WorldRef;
import totelumarpinades.registries.internal.LoadedPath;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

//? if <1.17 {
/*import net.minecraft.world.phys.shapes.Shapes;
*///?}
//? if <1.18.2 {
/*import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
*///?}
//? if >=1.21.2 {
/*import net.minecraft.world.entity.EntitySpawnReason;
*///?}
//? if >=1.21.11 {
/*import net.minecraft.world.level.gamerules.GameRules;
*///?} else {
import net.minecraft.world.level.GameRules;
//?}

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
        return dimension(level);
    }

    static String dimension(Level level) {
        //? if >=1.16 {
        return Ids.of(level.dimension());
        //?} else {
        /*return net.minecraft.world.level.dimension.DimensionType.getName(level.dimension.getType()).toString();
        *///?}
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
        double k = LoadedPath.fraction(fromX, fromZ, toX, toZ, this::ready);
        Vec3 from = new Vec3(fromX, fromY, fromZ), to = new Vec3(fromX + (toX - fromX) * k, fromY + (toY - fromY) * k, fromZ + (toZ - fromZ) * k);
        //? if <1.14 {
        /*HitResult hit = level.rayTraceBlocks(from, to, net.minecraft.util.math.RayTraceFluidMode.NEVER, true, false);
        if (hit == null || hit.type != HitResult.Type.BLOCK) return null;
        net.minecraft.core.Direction side = hit.sideHit;
        return new BlockHit(Refs.block(level, hit.getBlockPos(), level.getBlockState(hit.getBlockPos())), hit.location.x, hit.location.y, hit.location.z,
                side.getStepX(), side.getStepY(), side.getStepZ());
        *///?} else {
        BlockHitResult hit = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity) who.raw()));
        if (hit.getType() == HitResult.Type.MISS) return null;
        Vec3 at = hit.getLocation();
        return new BlockHit(Refs.block(level, hit.getBlockPos(), level.getBlockState(hit.getBlockPos())), at.x, at.y, at.z,
                hit.getDirection().getStepX(), hit.getDirection().getStepY(), hit.getDirection().getStepZ());
        //?}
    }

    @Override
    public void sound(String id, double x, double y, double z, float volume, float pitch) {
        SoundEvent sound = (SoundEvent) Ids.find("minecraft:sound_event", id);
        if (sound != null) level.playSound(null, x, y, z, sound, SoundSource.PLAYERS, volume, pitch);
    }

    @Override
    public void particles(String id, double x, double y, double z, int count, double spread, double speed) {
        int cut = id.indexOf(' ');
        Object type = Ids.find("minecraft:particle_type", cut < 0 ? id : id.substring(0, cut));
        if (cut > 0) type = ofBlock(type, Ids.find("minecraft:block", id.substring(cut + 1)));
        if (type instanceof ParticleOptions && level instanceof ServerLevel) {
            ((ServerLevel) level).sendParticles((ParticleOptions) type, x, y, z, count, spread, spread, spread, speed);
        }
    }

    @SuppressWarnings("unchecked")
    private static Object ofBlock(Object type, Object block) {
        // The others do not know what to do with a block.
        if (!(block instanceof Block) || type != ParticleTypes.BLOCK && type != ParticleTypes.FALLING_DUST) return null;
        return new BlockParticleOption((ParticleType<BlockParticleOption>) type, ((Block) block).defaultBlockState());
    }

    @Override
    public void drop(ItemRef stack, double x, double y, double z) {
        // In stacks of their size: the game does not know how to save larger ones.
        for (ItemStack all = ((ItemStack) stack.raw()).copy(); !all.isEmpty(); ) level.addFreshEntity(new ItemEntity(level, x, y, z, all.split(all.getMaxStackSize())));
    }

    @Override
    public void experience(double x, double y, double z, int amount) {
        level.addFreshEntity(new ExperienceOrb(level, x, y, z, amount));
    }

    @Override
    public String biome(double x, double y, double z) {
        //? if >=1.18.2 {
        return level.getBiome(pos(x, y, z)).unwrapKey().map(Ids::of).orElse("");
        //?} else {
        /*Biome b = level.getBiome(pos(x, y, z));
        //? if >=1.16.2 {
        ResourceLocation id = level.registryAccess().registryOrThrow(Registry.BIOME_REGISTRY).getKey(b);
        //?} else {
        /^ResourceLocation id = Registry.BIOME.getKey(b);
        ^///?}
        return id == null ? "" : id.toString();
        *///?}
    }

    @Override
    public int light(double x, double y, double z) {
        return level.getMaxLocalRawBrightness(pos(x, y, z));
    }

    @Override
    public boolean isRaining() {
        return level.isRaining();
    }

    @Override
    public boolean isThundering() {
        return level.isThundering();
    }

    @Override
    public int hour() {
        return (int) Math.floorMod(time(), 24000L);
    }

    @Override
    public long time() {
        //? if >=26.1 {
        /*return level.getDefaultClockTime();
        *///?} else {
        return level.getDayTime();
        //?}
    }

    @Override
    public boolean isWater(double x, double y, double z) {
        return level.getFluidState(pos(x, y, z)).is(FluidTags.WATER);
    }

    @Override
    public boolean isPeaceful() {
        return level.getDifficulty() == Difficulty.PEACEFUL;
    }

    @Override
    public boolean isLoaded(double x, double z) {
        return ready((int) Math.floor(x) >> 4, (int) Math.floor(z) >> 4);
    }

    /** The game says that it has a chunk as soon as someone asks for it, and then looking at it waits until it is made. */
    boolean ready(int cx, int cz) {
        return chunk(level, cx, cz) != null;
    }

    static net.minecraft.world.level.chunk.LevelChunk chunk(Level level, int cx, int cz) {
        //? if >=1.14.4 {
        return level.getChunkSource().getChunkNow(cx, cz);
        //?} else {
        /*// Without waiting for one that is still on its way.
        return level.getChunkSource().hasChunk(cx, cz) ? level.getChunkSource().getChunk(cx, cz, false) : null;
        *///?}
    }

    @Override
    public double floor(double x, double y, double z, double down) {
        if (!isLoaded(x, z)) return Double.NaN;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        int bx = (int) Math.floor(x), bz = (int) Math.floor(z);
        for (int by = (int) Math.floor(y), last = (int) Math.floor(y - down) - 1; by >= last; by--) {
            VoxelShape s = level.getBlockState(p.set(bx, by, bz)).getCollisionShape(level, p);
            if (s.isEmpty()) continue;
            double top = by + top(s, x - bx, z - bz);
            if (top > y + 1e-4) return Double.NaN;
            if (top >= y - down) return top;
        }
        return Double.NaN;
    }

    /** Height of a block at one of its points, or something very low where it has nothing. */
    private static double top(VoxelShape s, double x, double z) {
        //? if >=1.17 {
        return s.max(Direction.Axis.Y, z, x);
        //?} else {
        /*// The servers do not have that question yet.
        double top = Double.NEGATIVE_INFINITY;
        if (s == Shapes.block()) return 1;
        for (AABB b : s.toAabbs()) if (x >= b.minX && x < b.maxX && z >= b.minZ && z < b.maxZ) top = Math.max(top, b.maxY);
        return top;
        *///?}
    }

    @Override
    public int surface(double x, double z) {
        return level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(x), (int) Math.floor(z));
    }

    @Override
    public int canopy(double x, double z) {
        return level.getHeight(Heightmap.Types.MOTION_BLOCKING, (int) Math.floor(x), (int) Math.floor(z));
    }

    @Override
    public BlockRef block(double x, double y, double z) {
        BlockPos p = pos(x, y, z);
        return Refs.block(level, p, level.getBlockState(p));
    }

    /** Whether creatures may change the world. */
    private boolean griefing() {
        if (!(level instanceof ServerLevel)) return false;
        //? if >=1.21.11 {
        /*return ((ServerLevel) level).getGameRules().get(GameRules.MOB_GRIEFING);
        *///?} else {
        return ((ServerLevel) level).getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
        //?}
    }

    @Override
    public boolean setBlock(double x, double y, double z, String id) {
        int cut = id.indexOf('[');
        Object found = Ids.find("minecraft:block", cut < 0 ? id : id.substring(0, cut));
        if (!(found instanceof Block) || !griefing()) return false;
        BlockState state = ((Block) found).defaultBlockState();
        if (cut > 0) {
            for (String s : id.substring(cut + 1, id.length() - 1).split(",")) {
                int e = s.indexOf('=');
                Property<?> p = e < 0 ? null : ((Block) found).getStateDefinition().getProperty(s.substring(0, e).trim());
                if (p != null) state = with(state, p, s.substring(e + 1).trim());
            }
        }
        return level.setBlock(pos(x, y, z), state, 3);
    }

    private static <T extends Comparable<T>> BlockState with(BlockState state, Property<T> p, String value) {
        return p.getValue(value).map(v -> state.setValue(p, v)).orElse(state);
    }

    @Override
    public boolean breakBlock(double x, double y, double z, boolean drops) {
        BlockPos p = pos(x, y, z);
        return griefing() && !level.getBlockState(p).isAir() && level.destroyBlock(p, drops);
    }

    @Override
    public List<PlayerRef> players() {
        List<PlayerRef> all = new ArrayList<>();
        for (Player p : level.players()) all.add(new PlayerImpl(p));
        return all;
    }

    @Override
    public EntityRef spawnReady(String type, double x, double y, double z, float yaw) {
        return level instanceof ServerLevel ? Fighting.spawnReady((ServerLevel) level, type, x, y, z, yaw) : null;
    }

    @Override
    public List<EntityRef> spawnNaturally(double x, double y, double z) {
        return level instanceof ServerLevel ? Fighting.spawnNaturally((ServerLevel) level, pos(x, y, z)) : new ArrayList<>();
    }

    @Override
    public int monsters() {
        return level instanceof ServerLevel ? Fighting.monsters((ServerLevel) level) : 0;
    }

    @Override
    public int monsterLimit() {
        return level instanceof ServerLevel ? Fighting.monsterLimit((ServerLevel) level) : 0;
    }

    @Override
    public boolean spawnsMobs() {
        return level instanceof ServerLevel && Fighting.spawnsMobs((ServerLevel) level);
    }

    @Override
    public File folder() {
        //? if >=1.16 {
        return ((ServerLevel) level).getServer().getWorldPath(LevelResource.ROOT).toFile();
        //?} else {
        /*return ((ServerLevel) level).getLevelStorage().getFolder();
        *///?}
    }

    @Override
    public Object raw() {
        return level;
    }
}