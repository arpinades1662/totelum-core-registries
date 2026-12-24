package totelumarpinades.registries.api;

/**
 * Ids of the most used registries. Any other registry works too: pass its id as text.
 *
 * <p>In 1.12.2 only ITEM, BLOCK, SOUND_EVENT, MOB_EFFECT, POTION, ENCHANTMENT, BIOME and ENTITY_TYPE exist.
 */
public final class RegistryIds {
    public static final String ITEM = "minecraft:item";
    public static final String BLOCK = "minecraft:block";
    public static final String SOUND_EVENT = "minecraft:sound_event";
    public static final String ENTITY_TYPE = "minecraft:entity_type";
    public static final String BLOCK_ENTITY_TYPE = "minecraft:block_entity_type";
    public static final String MENU = "minecraft:menu";
    public static final String MOB_EFFECT = "minecraft:mob_effect";
    public static final String POTION = "minecraft:potion";
    public static final String PARTICLE_TYPE = "minecraft:particle_type";
    public static final String ATTRIBUTE = "minecraft:attribute";
    public static final String FLUID = "minecraft:fluid";
    public static final String RECIPE_TYPE = "minecraft:recipe_type";
    public static final String RECIPE_SERIALIZER = "minecraft:recipe_serializer";
    public static final String VILLAGER_PROFESSION = "minecraft:villager_profession";
    public static final String POINT_OF_INTEREST_TYPE = "minecraft:point_of_interest_type";
    /** From 1.20. In older versions use {@link ModContext#tab(String)}. */
    public static final String CREATIVE_MODE_TAB = "minecraft:creative_mode_tab";
    /** From 1.20.5. */
    public static final String DATA_COMPONENT_TYPE = "minecraft:data_component_type";
    /** Code registry up to 1.20.6; from 1.21 enchantments are data files. */
    public static final String ENCHANTMENT = "minecraft:enchantment";
    /** Only a code registry in 1.12.2 and 1.16.5-1.17.1 Forge; later biomes are data files. */
    public static final String BIOME = "minecraft:worldgen/biome";
    public static final String FEATURE = "minecraft:worldgen/feature";

    private RegistryIds() {
    }
}