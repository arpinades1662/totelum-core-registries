package totelumarpinades.registries.impl;

import net.minecraft.core.Registry;
//? if >=1.16 {
import net.minecraft.resources.ResourceKey;
//?}
import net.minecraft.resources.ResourceLocation;
//? if >=1.19.3 {
import net.minecraft.core.registries.BuiltInRegistries;
//?}

/** Ids and registry lookups, which Mojang has renamed several times. */
public final class Ids {
    private Ids() {
    }

    public static ResourceLocation of(String id) {
        //? if >=1.21 {
        /*return ResourceLocation.parse(id);
        *///?} else {
        return new ResourceLocation(id);
        //?}
    }

    //? if >=1.16 {
    public static String of(ResourceKey<?> key) {
        //? if >=1.21.11 {
        /*return key.identifier().toString();
        *///?} else {
        return key.location().toString();
        //?}
    }
    //?}

    /** The registry of registries. Throws if this version of the game does not have it. */
    @SuppressWarnings("unchecked")
    public static Registry<Object> registry(String id) {
        //? if >=1.21.2 {
        /*Object found = BuiltInRegistries.REGISTRY.getValue(of(id));
        *///?} elif >=1.19.3 {
        Object found = BuiltInRegistries.REGISTRY.get(of(id));
        //?} else {
        /*Object found = Registry.REGISTRY.get(of(id));
        *///?}
        if (found == null) throw new IllegalArgumentException("This Minecraft version has no registry " + id);
        return (Registry<Object>) found;
    }

    /** Something from a registry, or null if this version does not have it. */
    public static Object find(String registry, String id) {
        Registry<Object> all = registry(registry);
        ResourceLocation key = of(id);
        // Some registries answer with a default value instead of null.
        //? if >=1.17 {
        if (!all.containsKey(key)) return null;
        //?} else {
        /*// In 1.16.5 containsKey only exists on the client.
        if (!all.getOptional(key).isPresent()) return null;
        *///?}
        //? if >=1.21.2 {
        /*return all.getValue(key);
        *///?} else {
        return all.get(key);
        //?}
    }

    public static String ofEntity(net.minecraft.world.entity.EntityType<?> type) {
        //? if >=1.19.3 {
        return BuiltInRegistries.ENTITY_TYPE.getKey(type).toString();
        //?} else {
        /*return Registry.ENTITY_TYPE.getKey(type).toString();
        *///?}
    }

    public static String ofBlock(net.minecraft.world.level.block.Block block) {
        //? if >=1.19.3 {
        return BuiltInRegistries.BLOCK.getKey(block).toString();
        //?} else {
        /*return Registry.BLOCK.getKey(block).toString();
        *///?}
    }
}