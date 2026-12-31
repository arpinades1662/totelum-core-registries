//? if <1.11.2 {
package totelumarpinades.registries.old;

import net.minecraft.entity.EntityLiving;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;

public final class OnBiomeSpawnListEntry {
    private OnBiomeSpawnListEntry() {
    }

    public static EntityLiving newInstance(Biome.SpawnListEntry who, World world) throws Exception {
        return who.entityClass.getConstructor(World.class).newInstance(world);
    }
}
//?}
