package totelumarpinades.registries.impl;

import net.minecraft.block.Block;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;
import totelumarpinades.registries.api.BlockRef;
import totelumarpinades.registries.api.EntityRef;
import totelumarpinades.registries.api.ItemRef;
import totelumarpinades.registries.api.PlayerRef;
import totelumarpinades.registries.api.WorldRef;
import totelumarpinades.registries.internal.LoadedPath;

import java.io.File;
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
        // Without a filter the game leaves out those who only watch.
        for (Entity e : world.getEntitiesWithinAABB(Entity.class, new AxisAlignedBB(minX, minY, minZ, maxX, maxY, maxZ), e -> true)) found.add(new EntityImpl(e));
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
        double k = LoadedPath.fraction(fromX, fromZ, toX, toZ, this::ready);
        Vec3d from = new Vec3d(fromX, fromY, fromZ), way = new Vec3d((toX - fromX) * k, (toY - fromY) * k, (toZ - fromZ) * k);
        // The game gives up after two hundred blocks.
        int parts = (int) Math.max(1, Math.min(64, Math.ceil(way.length() / 100)));
        RayTraceResult hit = null;
        for (int i = 0; i < parts && hit == null; i++) {
            hit = world.rayTraceBlocks(from.add(way.scale(i / (double) parts)), from.add(way.scale((i + 1) / (double) parts)), false, true, false);
        }
        if (hit == null || hit.typeOfHit != RayTraceResult.Type.BLOCK) return null;
        net.minecraft.util.EnumFacing side = /*? if >=1.8 {*/hit.sideHit/*?} else {*//*net.minecraft.util.EnumFacing.byIndex(hit.sideHit)*//*?}*/;
        return new BlockHit(Hooks.ref(world, hit.getBlockPos(), world.getBlockState(hit.getBlockPos())), hit.hitVec.x, hit.hitVec.y, hit.hitVec.z,
                side.getXOffset(), side.getYOffset(), side.getZOffset());
    }

    @Override
    public void sound(String id, double x, double y, double z, float volume, float pitch) {
        SoundEvent sound = OldNames.sound(id);
        if (sound != null) world.playSound(null, x, y, z, sound, /*? if >=1.9 {*/SoundCategory.PLAYERS/*?} else {*//*null*//*?}*/, volume, pitch);
    }

    @Override
    public void particles(String id, double x, double y, double z, int count, double spread, double speed) {
        int cut = id.indexOf(' ');
        EnumParticleTypes type = EnumParticleTypes.getByName(OldNames.particle(cut < 0 ? id : id.substring(0, cut)));
        // Those made of a block cannot go without it, nor the others with one.
        if (type == null || !(world instanceof WorldServer) || type.getArgumentCount() > 0 != cut > 0) return;
        if (cut < 0) {
            ((WorldServer) world).spawnParticle(type, x, y, z, count, spread, spread, spread, speed, new int[0]);
            return;
        }
        IBlockState of = OldBlocks.near(id.substring(cut + 1));
        if (of != null && of.getBlock() != Blocks.AIR) ((WorldServer) world).spawnParticle(type, x, y, z, count, spread, spread, spread, speed, new int[]{Block.getStateId(of)});
    }

    @Override
    public void drop(ItemRef stack, double x, double y, double z) {
        // On a client it would be a ghost that nobody can pick up.
        if (world.isRemote) return;
        // In stacks of their size: the game does not know how to save larger ones.
        for (ItemStack all = ((ItemStack) stack.raw()).copy(); !all.isEmpty(); ) world.spawnEntity(new EntityItem(world, x, y, z, all.splitStack(all.getMaxStackSize())));
    }

    @Override
    public void experience(double x, double y, double z, int amount) {
        if (!world.isRemote) world.spawnEntity(new EntityXPOrb(world, x, y, z, amount));
    }

    @Override
    public String biome(double x, double y, double z) {
        return OldNames.biome(world.getBiome(new BlockPos(x, y, z)).getRegistryName());
    }

    @Override
    public int light(double x, double y, double z) {
        return world.getLightFromNeighbors(new BlockPos(x, y, z));
    }

    @Override
    public boolean isRaining() {
        return world.isRaining();
    }

    @Override
    public boolean isThundering() {
        return world.isThundering();
    }

    @Override
    public int hour() {
        return (int) Math.floorMod(time(), 24000L);
    }

    @Override
    public long time() {
        return world.getWorldTime();
    }

    @Override
    public boolean isWater(double x, double y, double z) {
        return world.getBlockState(new BlockPos(x, y, z)).getMaterial() == Material.WATER;
    }

    @Override
    public boolean isPeaceful() {
        return world.getDifficulty() == EnumDifficulty.PEACEFUL;
    }

    @Override
    public boolean isLoaded(double x, double z) {
        return ready((int) Math.floor(x) >> 4, (int) Math.floor(z) >> 4);
    }

    /** The clients say that they have them all, unless empty ones do not count. */
    private boolean ready(int cx, int cz) {
        return world.isBlockLoaded(new BlockPos(cx << 4, 64, cz << 4), false);
    }

    @Override
    public double floor(double x, double y, double z, double down) {
        if (!isLoaded(x, z)) return Double.NaN;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        int bx = (int) Math.floor(x), bz = (int) Math.floor(z);
        List<AxisAlignedBB> boxes = new ArrayList<>();
        for (int by = (int) Math.floor(y), last = (int) Math.floor(y - down) - 1; by >= last; by--) {
            IBlockState s = world.getBlockState(p.setPos(bx, by, bz));
            if (s.getMaterial() == Material.AIR) continue;
            // Fences and stairs look at what is beside them, which would load it.
            boolean alone = ((bx + 1 & 15) < 2 || (bz + 1 & 15) < 2) && !world.isAreaLoaded(p, 1, false);
            boxes.clear();
            s.addCollisionBoxToList(world, p, new AxisAlignedBB(x - 1e-4, by - 1, z - 1e-4, x + 1e-4, by + 2, z + 1e-4), boxes, null, alone);
            double top = Double.NEGATIVE_INFINITY;
            for (AxisAlignedBB b : boxes) top = Math.max(top, b.maxY);
            if (top > y + 1e-4) return Double.NaN;
            if (top >= y - down) return top;
        }
        return Double.NaN;
    }

    @Override
    public int surface(double x, double z) {
        return top(x, z, false);
    }

    @Override
    public int canopy(double x, double z) {
        return top(x, z, true);
    }

    /** The game keeps these heights only since 1.13. */
    private int top(double x, double z, boolean leaves) {
        int bx = (int) Math.floor(x), bz = (int) Math.floor(z);
        if (!ready(bx >> 4, bz >> 4)) return 0;
        ExtendedBlockStorage[] sections = world.getChunk(bx >> 4, bz >> 4).getBlockStorageArray();
        for (int i = sections.length - 1; i >= 0; i--) {
            if (sections[i] == null || sections[i].isEmpty()) continue;
            for (int y = 15; y >= 0; y--) {
                IBlockState s = sections[i].get(bx & 15, y, bz & 15);
                Material m = s.getMaterial();
                if ((m.blocksMovement() || m.isLiquid()) && (leaves || !(s.getBlock() instanceof BlockLeaves))) return i * 16 + y + 1;
            }
        }
        return 0;
    }

    @Override
    public BlockRef block(double x, double y, double z) {
        BlockPos p = new BlockPos(x, y, z);
        return Hooks.ref(world, p, world.getBlockState(p));
    }

    /** Whether creatures may change the world. */
    private boolean griefing() {
        return !world.isRemote && world.getGameRules().getBoolean("mobGriefing");
    }

    @Override
    public boolean setBlock(double x, double y, double z, String id) {
        IBlockState s = griefing() ? OldBlocks.near(id) : null;
        return s != null && world.setBlockState(new BlockPos(x, y, z), s, 3);
    }

    @Override
    public boolean breakBlock(double x, double y, double z, boolean drops) {
        return griefing() && world.destroyBlock(new BlockPos(x, y, z), drops);
    }

    @Override
    public List<PlayerRef> players() {
        List<PlayerRef> all = new ArrayList<>();
        for (EntityPlayer p : world.playerEntities) all.add(new PlayerImpl(p));
        return all;
    }

    @Override
    public EntityRef spawnReady(String type, double x, double y, double z, float yaw) {
        return world instanceof WorldServer ? Fighting.spawnReady((WorldServer) world, type, x, y, z, yaw) : null;
    }

    @Override
    public List<EntityRef> spawnNaturally(double x, double y, double z) {
        return world instanceof WorldServer ? Fighting.spawnNaturally((WorldServer) world, new BlockPos(x, y, z)) : new ArrayList<>();
    }

    @Override
    public int monsters() {
        return world instanceof WorldServer ? Fighting.monsters((WorldServer) world) : 0;
    }

    @Override
    public int monsterLimit() {
        return world instanceof WorldServer ? Fighting.monsterLimit((WorldServer) world) : 0;
    }

    @Override
    public boolean spawnsMobs() {
        return !world.isRemote && world.getGameRules().getBoolean("doMobSpawning");
    }

    @Override
    public File folder() {
        return world.getSaveHandler().getWorldDirectory();
    }

    @Override
    public Object raw() {
        return world;
    }
}
