//? if forge && <1.14 {
/*package totelumarpinades.registries.impl;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

// What came with 1.14, for 1.13.2: build.gradle.kts sends here whoever asks for it.
public final class Before14 {
    private Before14() {
    }

    // Forge named its registries its own way; the rest of the game already had the names of now.
    private static final String[][] REGISTRIES = {{"block", "blocks"}, {"item", "items"}, {"mob_effect", "potions"}, {"potion", "potiontypes"},
            {"biome", "biomes"}, {"sound_event", "soundevents"}, {"enchantment", "enchantments"}, {"entity_type", "entities"},
            {"block_entity_type", "tileentities"}, {"villager_profession", "villagerprofessions"}};

    // The name of now of a registry of Forge.
    static String registry(String forge) {
        for (String[] r : REGISTRIES) if (forge.equals("minecraft:" + r[1])) return "minecraft:" + r[0];
        return forge;
    }

    // What Forge calls a registry.
    static String forge(String registry) {
        for (String[] r : REGISTRIES) if (registry.equals("minecraft:" + r[0])) return "minecraft:" + r[1];
        return registry;
    }

    public static Vec3 motion(Entity e) {
        return new Vec3(e.motionX, e.motionY, e.motionZ);
    }

    public static void motion(Entity e, Vec3 v) {
        e.motionX = v.x;
        e.motionY = v.y;
        e.motionZ = v.z;
    }

    public static double lerp(double part, double from, double to) {
        return from + part * (to - from);
    }

    public static float lerp(float part, float from, float to) {
        return from + part * (to - from);
    }

    public static float rotLerp(float part, float from, float to) {
        return from + part * Mth.wrapDegrees(to - from);
    }
}
*///?}
