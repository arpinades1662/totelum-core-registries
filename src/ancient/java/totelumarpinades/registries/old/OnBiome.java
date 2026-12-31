//? if <1.9 {
package totelumarpinades.registries.old;

import net.minecraft.util.ResourceLocation;
import net.minecraft.world.biome.Biome;

public final class OnBiome {
    private OnBiome() {
    }

    /** Those of 1.12.2, which has the same numbers. */
    private static final String[] NAMES = ("ocean plains desert extreme_hills forest taiga swampland river hell sky frozen_ocean frozen_river ice_flats ice_mountains mushroom_island mushroom_island_shore beaches desert_hills forest_hills taiga_hills smaller_extreme_hills jungle jungle_hills jungle_edge "
            + "deep_ocean stone_beach cold_beach birch_forest birch_forest_hills roofed_forest taiga_cold taiga_cold_hills redwood_taiga redwood_taiga_hills extreme_hills_with_trees savanna savanna_rock mesa mesa_rock mesa_clear_rock").split(" ");
    /** Each one of these is this much after the one it comes from. */
    private static final int MUTATED = 128;

    public static ResourceLocation getRegistryName(Biome b) {
        int id = b.biomeID;
        if (id >= 0 && id < NAMES.length) return new ResourceLocation(NAMES[id]);
        if (id == 127) return new ResourceLocation("void");
        if (id >= MUTATED && id < MUTATED + NAMES.length) return new ResourceLocation("mutated_" + NAMES[id - MUTATED]);
        // Those of the mods only have the name that the players see.
        return new ResourceLocation(b.biomeName.trim().toLowerCase(java.util.Locale.ROOT).replace(" ", "_"));
    }
}
//?}
