//? if <1.8 {
package totelumarpinades.registries.old;

import net.minecraft.entity.EnumCreatureType;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.Biome;

import java.util.List;

public final class OnWorldServer {
    private OnWorldServer() {
    }

    /** The numbers go in the name: that of the item with its damage, or that of the block with its metadata. */
    public static void spawnParticle(WorldServer world, EnumParticleTypes type, double x, double y, double z, int count, double spreadX, double spreadY, double spreadZ, double speed, int... more) {
        String name = type.getParticleName();
        if (type.getArgumentCount() == 1) {
            if (more.length < 1) return;
            name += (more[0] & 4095) + "_" + (more[0] >> 12 & 15);
        } else if (type.getArgumentCount() == 2) {
            if (more.length < 1) return;
            name += more[0] + "_" + (more.length > 1 ? more[1] : 0);
        }
        world.func_147487_a(name, x, y, z, count, spreadX, spreadY, spreadZ, speed);
    }

    public static Biome.SpawnListEntry getSpawnListEntryForTypeAt(WorldServer world, EnumCreatureType type, BlockPos at) {
        return world.spawnRandomCreature(type, at.getX(), at.getY(), at.getZ());
    }

    @SuppressWarnings("rawtypes")
    public static boolean canCreatureTypeSpawnHere(WorldServer world, EnumCreatureType type, Biome.SpawnListEntry who, BlockPos at) {
        List all = world.getChunkProvider().getPossibleCreatures(type, at.getX(), at.getY(), at.getZ());
        all = net.minecraftforge.event.ForgeEventFactory.getPotentialSpawns(world, type, at.getX(), at.getY(), at.getZ(), all);
        return all != null && all.contains(who);
    }
}
//?}
