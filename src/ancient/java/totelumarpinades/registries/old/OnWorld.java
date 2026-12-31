//? if <1.11.2 {
package totelumarpinades.registries.old;

//? if <1.9 {
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
//?}
//? if <1.8 {
import com.google.common.base.Predicate;
import net.minecraft.block.state.IBlockState;
import net.minecraft.command.IEntitySelector;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
//?}
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.List;

public final class OnWorld {
    private OnWorld() {
    }

    public static boolean isOutsideBuildHeight(World world, BlockPos at) {
        return at.getY() < 0 || at.getY() >= 256;
    }

    //? if <1.9 {
    public static List<AxisAlignedBB> getCollisionBoxes(World world, Entity who, AxisAlignedBB box) {
        return who == null ? world./*? if >=1.8.9 {*/getCollisionBoxes/*?} else {*//*func_147461_a*//*?}*/(box) : world.getCollidingBoundingBoxes(who, box);
    }

    public static boolean collidesWithAnyBlock(World world, AxisAlignedBB box) {
        return !getCollisionBoxes(world, null, box).isEmpty();
    }

    /** All that are near hear it but the player, who hears it by itself. */
    public static void playSound(World world, EntityPlayer but, double x, double y, double z, SoundEvent sound, SoundCategory kind, float volume, float pitch) {
        if (world.isRemote) return;
        String name = sound.getSoundName().toString();
        if (but != null) world.playSoundToNearExcept(but, name, volume, pitch);
        else world.playSoundEffect(x, y, z, name, volume, pitch);
    }

    public static void playSound(World world, double x, double y, double z, SoundEvent sound, SoundCategory kind, float volume, float pitch, boolean late) {
        world.playSound(x, y, z, sound.getSoundName().toString(), volume, pitch, late);
    }
    //?}

    //? if <1.8 {
    public static IBlockState getBlockState(World world, BlockPos at) {
        return OnIBlockAccess.getBlockState(world, at);
    }

    public static boolean setBlockState(World world, BlockPos at, IBlockState to, int how) {
        return world.setBlock(at.getX(), at.getY(), at.getZ(), to.getBlock(), States.meta(to), how);
    }

    public static boolean setBlockState(World world, BlockPos at, IBlockState to) {
        return setBlockState(world, at, to, 3);
    }

    public static boolean isAirBlock(World world, BlockPos at) {
        return world.isAirBlock(at.getX(), at.getY(), at.getZ());
    }

    public static boolean canSeeSky(World world, BlockPos at) {
        return world.canBlockSeeTheSky(at.getX(), at.getY(), at.getZ());
    }

    public static Biome getBiome(World world, BlockPos at) {
        return world.getBiomeGenForCoords(at.getX(), at.getZ());
    }

    public static int getLightFromNeighbors(World world, BlockPos at) {
        return world.getBlockLightValue(at.getX(), at.getY(), at.getZ());
    }

    public static int getLightFor(World world, EnumSkyBlock kind, BlockPos at) {
        return world.getSavedLightValue(kind, at.getX(), at.getY(), at.getZ());
    }

    @SideOnly(Side.CLIENT)
    public static int getCombinedLight(World world, BlockPos at, int least) {
        return world.getLightBrightnessForSkyBlocks(at.getX(), at.getY(), at.getZ(), least);
    }

    public static boolean isBlockLoaded(World world, BlockPos at) {
        return isBlockLoaded(world, at, true);
    }

    /** The clients say that they have them all, but those that they do not have are empty. */
    public static boolean isBlockLoaded(World world, BlockPos at, boolean emptyToo) {
        return at.getY() >= 0 && at.getY() < 256 && loaded(world, at.getX() >> 4, at.getZ() >> 4, emptyToo);
    }

    private static boolean loaded(World world, int x, int z, boolean emptyToo) {
        return world.getChunkProvider().chunkExists(x, z) && (emptyToo || !world.isRemote || !world.getChunk(x, z).isEmpty());
    }

    public static boolean isAreaLoaded(World world, BlockPos at, int far) {
        return isAreaLoaded(world, at, far, true);
    }

    public static boolean isAreaLoaded(World world, BlockPos at, int far, boolean emptyToo) {
        return isAreaLoaded(world, at.add(-far, -far, -far), at.add(far, far, far), emptyToo);
    }

    public static boolean isAreaLoaded(World world, BlockPos from, BlockPos to, boolean emptyToo) {
        if (to.getY() < 0 || from.getY() >= 256) return false;
        for (int x = from.getX() >> 4; x <= to.getX() >> 4; x++) for (int z = from.getZ() >> 4; z <= to.getZ() >> 4; z++) if (!loaded(world, x, z, emptyToo)) return false;
        return true;
    }

    public static boolean destroyBlock(World world, BlockPos at, boolean drops) {
        return world.breakBlock(at.getX(), at.getY(), at.getZ(), drops);
    }

    public static BlockPos getSpawnPoint(World world) {
        return new BlockPos(world.getWorldInfo().getSpawnX(), world.getWorldInfo().getSpawnY(), world.getWorldInfo().getSpawnZ());
    }

    public static boolean isAnyPlayerWithinRangeAt(World world, double x, double y, double z, double far) {
        return world.getClosestPlayer(x, y, z, far) != null;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static List getEntitiesWithinAABB(World world, Class type, AxisAlignedBB box, Predicate which) {
        return world.selectEntitiesWithinAABB(type, box, new IEntitySelector() {
            @Override
            public boolean isEntityApplicable(Entity e) {
                return which.apply(e);
            }
        });
    }
    //?}
}
//?}
