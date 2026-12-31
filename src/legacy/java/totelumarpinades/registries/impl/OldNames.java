package totelumarpinades.registries.impl;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Names from 1.13 on for things that 1.12.2 called differently or kept as variants of one. */
public final class OldNames {
    /**
     * Modern blocks and what they were, in pairs. After the slash goes the damage of the item, if that is the item of the block.
     * The first one with a name is the one to place, and the first one that fits a state gives it its name.
     */
    static final List<String[]> BLOCKS = new ArrayList<>();
    private static final Map<String, String> OLD = new HashMap<>();
    private static final Map<String, String> MODERN = new HashMap<>();
    private static final Map<String, String> ENTITIES = new HashMap<>();
    private static final Map<String, String> MODERN_ENTITIES = new HashMap<>();
    private static final Map<String, String> BIOMES = new HashMap<>();
    private static final Map<String, String> PARTICLES = new HashMap<>();
    /** The first part of the names, up to the last point, or whole ones. */
    private static final Map<String, String> SOUNDS = new HashMap<>();

    static {
        String[] woods = {"oak", "spruce", "birch", "jungle", "acacia", "dark_oak"};
        for (int i = 0; i < woods.length; i++) {
            String w = woods[i], two = i < 4 ? "" : "2", v = "[variant=" + w;
            blocks(w + "_planks planks/" + i + v + "] " + w + "_sapling sapling/" + i + "[type=" + w + "] "
                    + w + "_wood log" + two + v + ",axis=none] " + w + "_log log" + two + "/" + i % 4 + v + "] "
                    + w + "_leaves leaves" + two + "/" + i % 4 + v + "]");
            slab(w + "_slab", "wooden_slab", "double_wooden_slab", i, w);
        }
        String[] colors = {"white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray", "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black"};
        for (int i = 0; i < colors.length; i++) {
            String c = colors[i], old = "/" + i + "[color=" + (i == 8 ? "silver" : c) + "] ";
            blocks(c + "_wool wool" + old + c + "_stained_glass stained_glass" + old + c + "_stained_glass_pane stained_glass_pane" + old + c + "_carpet carpet" + old
                    + c + "_terracotta stained_hardened_clay" + old + c + "_concrete concrete" + old + c + "_concrete_powder concrete_powder" + old);
            items(c + "_bed bed/" + i + " " + c + "_banner banner/" + (15 - i));
        }
        blocks("light_gray_shulker_box silver_shulker_box/0 light_gray_glazed_terracotta silver_glazed_terracotta/0 red_bed bed white_banner standing_banner white_wall_banner wall_banner");
        blocks("granite stone/1[variant=granite] polished_granite stone/2[variant=smooth_granite] diorite stone/3[variant=diorite] polished_diorite stone/4[variant=smooth_diorite] "
                + "andesite stone/5[variant=andesite] polished_andesite stone/6[variant=smooth_andesite]");
        // What falls or flows is put as someone would pour it.
        blocks("water flowing_water water water lava flowing_lava lava lava red_sand sand/1[variant=red_sand] wet_sponge sponge/1[wet=true]");
        blocks("grass_block grass/0 coarse_dirt dirt/1[variant=coarse_dirt] podzol dirt/2[variant=podzol] dirt_path grass_path/0 snow snow_layer/0 snow_block snow/0");
        blocks("chiseled_sandstone sandstone/1[type=chiseled_sandstone] cut_sandstone sandstone/2[type=smooth_sandstone] "
                + "chiseled_red_sandstone red_sandstone/1[type=chiseled_red_sandstone] cut_red_sandstone red_sandstone/2[type=smooth_red_sandstone]");
        blocks("dead_bush deadbush/0 dead_bush tallgrass/0[type=dead_bush] short_grass tallgrass/1[type=tall_grass] grass tallgrass[type=tall_grass] fern tallgrass/2[type=fern] "
                + "sunflower double_plant/0[variant=sunflower] lilac double_plant/1[variant=syringa] tall_grass double_plant/2[variant=double_grass] "
                + "large_fern double_plant/3[variant=double_fern] rose_bush double_plant/4[variant=double_rose] peony double_plant/5[variant=paeonia]");
        blocks("dandelion yellow_flower/0 poppy red_flower/0[type=poppy] blue_orchid red_flower/1[type=blue_orchid] allium red_flower/2[type=allium] azure_bluet red_flower/3[type=houstonia] "
                + "red_tulip red_flower/4[type=red_tulip] orange_tulip red_flower/5[type=orange_tulip] white_tulip red_flower/6[type=white_tulip] pink_tulip red_flower/7[type=pink_tulip] "
                + "oxeye_daisy red_flower/8[type=oxeye_daisy]");
        blocks("lily_pad waterlily/0 sugar_cane reeds cobweb web/0 melon melon_block/0 carved_pumpkin pumpkin/0 jack_o_lantern lit_pumpkin/0 "
                + "mushroom_stem brown_mushroom_block[variant=stem] mushroom_stem brown_mushroom_block[variant=all_stem] "
                + "mushroom_stem red_mushroom_block[variant=stem] mushroom_stem red_mushroom_block[variant=all_stem]");
        blocks("smooth_stone double_stone_slab[variant=stone,seamless=true] smooth_sandstone double_stone_slab[variant=sandstone,seamless=true] "
                + "smooth_quartz double_stone_slab[variant=quartz,seamless=true] smooth_red_sandstone double_stone_slab2[variant=red_sandstone,seamless=true]");
        slab("smooth_stone_slab", "stone_slab", "double_stone_slab", 0, "stone");
        slab("sandstone_slab", "stone_slab", "double_stone_slab", 1, "sandstone");
        slab("petrified_oak_slab", "stone_slab", "double_stone_slab", 2, "wood_old");
        slab("cobblestone_slab", "stone_slab", "double_stone_slab", 3, "cobblestone");
        slab("brick_slab", "stone_slab", "double_stone_slab", 4, "brick");
        slab("stone_brick_slab", "stone_slab", "double_stone_slab", 5, "stone_brick");
        slab("nether_brick_slab", "stone_slab", "double_stone_slab", 6, "nether_brick");
        slab("quartz_slab", "stone_slab", "double_stone_slab", 7, "quartz");
        slab("red_sandstone_slab", "stone_slab2", "double_stone_slab2", 0, "red_sandstone");
        slab("purpur_slab", "purpur_slab", "purpur_double_slab", 0, "default");
        blocks("bricks brick_block/0 stone_bricks stonebrick/0[variant=stonebrick] mossy_stone_bricks stonebrick/1[variant=mossy_stonebrick] "
                + "cracked_stone_bricks stonebrick/2[variant=cracked_stonebrick] chiseled_stone_bricks stonebrick/3[variant=chiseled_stonebrick] "
                + "infested_stone monster_egg/0[variant=stone] infested_cobblestone monster_egg/1[variant=cobblestone] infested_stone_bricks monster_egg/2[variant=stone_brick] "
                + "infested_mossy_stone_bricks monster_egg/3[variant=mossy_brick] infested_cracked_stone_bricks monster_egg/4[variant=cracked_brick] "
                + "infested_chiseled_stone_bricks monster_egg/5[variant=chiseled_brick] mossy_cobblestone_wall cobblestone_wall/1[variant=mossy_cobblestone]");
        blocks("nether_bricks nether_brick/0 red_nether_bricks red_nether_brick/0 end_stone_bricks end_bricks/0 terracotta hardened_clay/0 nether_quartz_ore quartz_ore/0 "
                + "chiseled_quartz_block quartz_block/1[variant=chiseled] quartz_pillar quartz_block/2[variant=lines_y] quartz_pillar[axis=x] quartz_block[variant=lines_x] "
                + "quartz_pillar[axis=z] quartz_block[variant=lines_z] prismarine_bricks prismarine/1[variant=prismarine_bricks] dark_prismarine prismarine/2[variant=dark_prismarine] "
                + "magma_block magma/0 slime_block slime/0");
        blocks("oak_door wooden_door oak_trapdoor trapdoor/0 oak_fence fence/0 oak_fence_gate fence_gate/0 oak_button wooden_button/0 oak_pressure_plate wooden_pressure_plate/0 "
                + "oak_sign standing_sign oak_wall_sign wall_sign cobblestone_stairs stone_stairs/0 powered_rail golden_rail/0 note_block noteblock/0 spawner mob_spawner/0 "
                + "moving_piston piston_extension nether_portal portal chipped_anvil anvil/1[damage=1] damaged_anvil anvil/2[damage=2] skeleton_skull skull");
        blocks("furnace[lit=true] lit_furnace redstone_ore[lit=true] lit_redstone_ore redstone_lamp[lit=true] lit_redstone_lamp daylight_detector[inverted=true] daylight_detector_inverted "
                + "repeater unpowered_repeater repeater[powered=true] powered_repeater comparator unpowered_comparator comparator[powered=true] powered_comparator "
                + "torch torch[facing=up] redstone_torch redstone_torch[facing=up] redstone_torch[lit=false] unlit_redstone_torch[facing=up]");
        for (String side : new String[]{"north", "south", "west", "east"}) {
            blocks("wall_torch torch[facing=" + side + "] redstone_wall_torch redstone_torch[facing=" + side + "] redstone_wall_torch[lit=false] unlit_redstone_torch[facing=" + side + "]");
        }

        items("coal coal/0 charcoal coal/1 cod fish/0 salmon fish/1 tropical_fish fish/2 pufferfish fish/3 cooked_cod cooked_fish/0 cooked_salmon cooked_fish/1 enchanted_golden_apple golden_apple/1 "
                + "ink_sac dye/0 red_dye dye/1 green_dye dye/2 cocoa_beans dye/3 lapis_lazuli dye/4 purple_dye dye/5 cyan_dye dye/6 light_gray_dye dye/7 gray_dye dye/8 pink_dye dye/9 lime_dye dye/10 "
                + "yellow_dye dye/11 light_blue_dye dye/12 magenta_dye dye/13 orange_dye dye/14 bone_meal dye/15 "
                + "skeleton_skull skull/0 wither_skeleton_skull skull/1 zombie_head skull/2 player_head skull/3 creeper_head skull/4 dragon_head skull/5 "
                + "sugar_cane reeds/0 oak_sign sign/0 oak_door wooden_door/0 oak_boat boat/0 melon_slice melon/0 glistering_melon_slice speckled_melon/0 nether_brick netherbrick/0 "
                + "popped_chorus_fruit chorus_fruit_popped/0 firework_rocket fireworks/0 firework_star firework_charge/0");
        for (String s : "13 cat blocks chirp far mall mellohi stal strad ward 11 wait".split(" ")) items("music_disc_" + s + " record_" + s + "/0");
        // Later these dyes stopped being the same as what they are made of.
        for (String[] p : pairs("black_dye dye/0 brown_dye dye/3 blue_dye dye/4 white_dye dye/15")) OLD.put(p[0], p[1]);

        for (String[] p : pairs("iron_golem villager_golem snow_golem snowman zombified_piglin zombie_pigman evoker evocation_illager vindicator vindication_illager illusioner illusion_illager "
                + "evoker_fangs evocation_fangs experience_orb xp_orb experience_bottle xp_bottle eye_of_ender eye_of_ender_signal end_crystal ender_crystal firework_rocket fireworks_rocket "
                + "command_block_minecart commandblock_minecart")) {
            ENTITIES.put(p[0], p[1]);
            MODERN_ENTITIES.put(p[1], p[0]);
        }
        for (String[] p : pairs("extreme_hills mountains smaller_extreme_hills mountain_edge extreme_hills_with_trees wooded_mountains swampland swamp hell nether_wastes sky the_end void the_void "
                + "ice_flats snowy_tundra ice_mountains snowy_mountains mushroom_island mushroom_fields mushroom_island_shore mushroom_field_shore beaches beach stone_beach stone_shore cold_beach snowy_beach "
                + "forest_hills wooded_hills roofed_forest dark_forest taiga_cold snowy_taiga taiga_cold_hills snowy_taiga_hills redwood_taiga giant_tree_taiga redwood_taiga_hills giant_tree_taiga_hills "
                + "savanna_rock savanna_plateau mesa badlands mesa_rock wooded_badlands_plateau mesa_clear_rock badlands_plateau mutated_plains sunflower_plains mutated_desert desert_lakes "
                + "mutated_extreme_hills gravelly_mountains mutated_extreme_hills_with_trees modified_gravelly_mountains mutated_forest flower_forest mutated_taiga taiga_mountains mutated_swampland swamp_hills "
                + "mutated_ice_flats ice_spikes mutated_jungle modified_jungle mutated_jungle_edge modified_jungle_edge mutated_birch_forest tall_birch_forest mutated_birch_forest_hills tall_birch_hills "
                + "mutated_roofed_forest dark_forest_hills mutated_taiga_cold snowy_taiga_mountains mutated_redwood_taiga giant_spruce_taiga mutated_redwood_taiga_hills giant_spruce_taiga_hills "
                + "mutated_savanna shattered_savanna mutated_savanna_rock shattered_savanna_plateau mutated_mesa eroded_badlands mutated_mesa_rock modified_wooded_badlands_plateau "
                + "mutated_mesa_clear_rock modified_badlands_plateau")) BIOMES.put(p[0], p[1]);

        plain(PARTICLES, "poof explode explosion largeexplode explosion_emitter hugeexplosion firework fireworksSpark electric_spark fireworksSpark bubble_pop bubble bubble_column_up bubble "
                + "fishing wake underwater suspended enchanted_hit magicCrit large_smoke largesmoke campfire_cosy_smoke largesmoke squid_ink largesmoke effect spell instant_effect instantSpell "
                + "entity_effect mobSpell ambient_entity_effect mobSpellAmbient witch witchMagic dripping_water dripWater dripping_lava dripLava angry_villager angryVillager happy_villager happyVillager "
                + "mycelium townaura enchant enchantmenttable dust reddust item_snowball snowballpoof item_slime slime rain droplet elder_guardian mobappearance dragon_breath dragonbreath end_rod endRod "
                + "damage_indicator damageIndicator sweep_attack sweepAttack totem_of_undying totem block blockdust falling_dust fallingdust");

        // Some blocks had no sounds of their own yet, and sounded like stone, sand or grass.
        plain(SOUNDS, "block.wool block.cloth block.ender_chest block.enderchest block.metal_pressure_plate block.metal_pressureplate block.stone_pressure_plate block.stone_pressureplate "
                + "block.wooden_pressure_plate block.wood_pressureplate block.wooden_button block.wood_button block.note_block block.note block.slime_block block.slime block.lily_pad block.waterlily "
                + "block.bone_block block.stone block.nether_bricks block.stone block.netherrack block.stone block.nether_ore block.stone block.soul_sand block.sand block.wet_grass block.grass "
                + "block.crop block.grass block.nether_wart block.grass block.vine block.ladder entity.armor_stand entity.armorstand entity.fishing_bobber entity.bobber "
                + "entity.ender_dragon entity.enderdragon entity.dragon_fireball entity.enderdragon_fireball entity.ender_eye entity.endereye entity.enderman entity.endermen "
                + "entity.ender_pearl entity.enderpearl entity.evoker_fangs entity.evocation_fangs entity.evoker entity.evocation_illager entity.vindicator entity.vindication_illager "
                + "entity.illusioner entity.illusion_illager entity.firework_rocket entity.firework entity.iron_golem entity.irongolem entity.snow_golem entity.snowman "
                + "entity.item_frame entity.itemframe entity.leash_knot entity.leashknot entity.lightning_bolt entity.lightning entity.lingering_potion entity.lingeringpotion "
                + "entity.magma_cube entity.magmacube entity.zombified_piglin entity.zombie_pig entity.zombie_pigman entity.zombie_pig music_disc record");
        plain(SOUNDS, "entity.parrot.imitate.ender_dragon entity.parrot.imitate.enderdragon entity.parrot.imitate.evoker entity.parrot.imitate.evocation_illager "
                + "entity.parrot.imitate.illusioner entity.parrot.imitate.illusion_illager entity.parrot.imitate.vindicator entity.parrot.imitate.vindication_illager "
                + "entity.parrot.imitate.magma_cube entity.parrot.imitate.magmacube entity.polar_bear.ambient_baby entity.polar_bear.baby_ambient entity.villager.trade entity.villager.trading "
                + "entity.zombie.attack_wooden_door entity.zombie.attack_door_wood entity.zombie.break_wooden_door entity.zombie.break_door_wood music.nether.nether_wastes music.nether "
                + "entity.player.splash.high_speed entity.player.splash entity.magma_cube.death_small entity.small_magmacube.death entity.magma_cube.hurt_small entity.small_magmacube.hurt "
                + "entity.magma_cube.squish_small entity.small_magmacube.squish entity.slime.death_small entity.small_slime.death entity.slime.hurt_small entity.small_slime.hurt "
                + "entity.slime.jump_small entity.small_slime.jump entity.slime.squish_small entity.small_slime.squish");
    }

    private OldNames() {
    }

    /** Words in pairs, with the names of the game. */
    private static List<String[]> pairs(String words) {
        List<String[]> all = new ArrayList<>();
        String[] w = words.trim().split(" +");
        for (int i = 0; i < w.length; i += 2) all.add(new String[]{"minecraft:" + w[i], "minecraft:" + w[i + 1]});
        return all;
    }

    private static void plain(Map<String, String> to, String words) {
        String[] w = words.split(" ");
        for (int i = 0; i < w.length; i += 2) to.put(w[i], w[i + 1]);
    }

    private static void blocks(String words) {
        for (String[] p : pairs(words)) {
            int slash = p[1].indexOf('/'), cut = p[1].indexOf('[');
            if (slash > 0) item(p[0], cut < 0 ? p[1] : p[1].substring(0, cut));
            BLOCKS.add(new String[]{p[0], slash < 0 ? p[1] : p[1].substring(0, slash) + (cut < 0 ? "" : p[1].substring(cut))});
        }
    }

    private static void slab(String modern, String half, String whole, int damage, String variant) {
        blocks(modern + " " + half + "/" + damage + "[variant=" + variant + ",half=bottom] " + modern + "[type=top] " + half + "[variant=" + variant + ",half=top] "
                + modern + "[type=double] " + whole + "[variant=" + variant + "]");
    }

    private static void items(String words) {
        for (String[] p : pairs(words)) item(p[0], p[1]);
    }

    private static void item(String modern, String old) {
        OLD.putIfAbsent(modern, old);
        MODERN.put(old, modern);
    }

    static ItemStack stack(String id, int count) {
        String old = OLD.getOrDefault(id, id);
        int cut = old.indexOf('/');
        Item item = (Item) Item.REGISTRY.getObject(new ResourceLocation(cut < 0 ? old : old.substring(0, cut)));
        return item == null ? ItemStack.EMPTY : new ItemStack(item, count, cut < 0 ? 0 : Integer.parseInt(old.substring(cut + 1)));
    }

    static String of(ItemStack stack) {
        String name = String.valueOf(stack.getItem().getRegistryName());
        return MODERN.getOrDefault(name + "/" + (stack.getHasSubtypes() || !stack.isItemStackDamageable() ? stack.getMetadata() : 0), name);
    }

    public static ResourceLocation entity(String id) {
        return new ResourceLocation(ENTITIES.getOrDefault(id, id));
    }

    static String entity(Entity e) {
        // These two are not in the registry.
        if (e instanceof EntityFishHook) return "minecraft:fishing_bobber";
        if (e instanceof EntityLightningBolt) return "minecraft:lightning_bolt";
        String id = String.valueOf(EntityList.getKey(e));
        return MODERN_ENTITIES.getOrDefault(id, id);
    }

    static String biome(ResourceLocation old) {
        return old == null ? "" : BIOMES.getOrDefault(old.toString(), old.toString());
    }

    static String particle(String id) {
        String name = id.substring(id.indexOf(':') + 1);
        return PARTICLES.getOrDefault(name, name);
    }

    /** Null if this version does not have it. */
    static Potion effect(String id) {
        return /*? if >=1.9 {*/Potion.REGISTRY.getObject(new ResourceLocation(id))/*?} else {*//*totelumarpinades.registries.old.OnPotion.byName(id)*//*?}*/;
    }

    /** Null if this version does not have it. */
    public static SoundEvent sound(String id) {
        SoundEvent same = SoundEvent.REGISTRY.getObject(new ResourceLocation(id));
        if (same != null || id.indexOf(':') >= 0 && !id.startsWith("minecraft:")) return same;
        String name = id.substring(id.indexOf(':') + 1), whole = SOUNDS.get(name);
        int cut = name.lastIndexOf('.');
        if (whole == null && cut > 0 && SOUNDS.containsKey(name.substring(0, cut))) whole = SOUNDS.get(name.substring(0, cut)) + name.substring(cut);
        return whole == null ? null : SoundEvent.REGISTRY.getObject(new ResourceLocation(whole));
    }
}
