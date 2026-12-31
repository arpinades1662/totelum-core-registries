package totelumarpinades.registries.impl;

import com.google.common.collect.MapMaker;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDoublePlant;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/** Blocks of 1.12.2 with the names and the states of the later versions. */
public final class OldBlocks {
    private static final Map<String, IBlockState> STATES = new HashMap<>();
    private static final Map<Block, List<Row>> ROWS = new IdentityHashMap<>();
    /** Creatures ask for the name of what is around them all the time. Both sides do, and the states never change. */
    private static final Map<IBlockState, String> NAMES = new MapMaker().weakKeys().makeMap();

    static {
        for (String[] p : OldNames.BLOCKS) {
            Row r = new Row();
            int cut = p[0].indexOf('[');
            r.name = cut < 0 ? p[0] : p[0].substring(0, cut);
            r.state = parse(p[1]);
            r.fixed = given(p[1]);
            /*? if <1.12 {*//*if (r.state == null || !r.known()) continue;*//*?}*/
            STATES.putIfAbsent(p[0], r.state);
            ROWS.computeIfAbsent(r.state.getBlock(), b -> new ArrayList<>()).add(r);
        }
    }

    private OldBlocks() {
    }

    private static final class Row {
        String name;
        IBlockState state;
        String[] fixed;

        //? if <1.12 {
        /*// Whether this version had it already.
        boolean known() {
            for (String f : fixed) {
                IProperty<?> p = property(state, f.substring(0, f.indexOf('=')));
                if (p == null || !p.parseValue(f.substring(f.indexOf('=') + 1)).isPresent()) return false;
            }
            return true;
        }
        *///?}

        boolean fits(IBlockState s) {
            for (String f : fixed) {
                IProperty<?> p = property(s, f.substring(0, f.indexOf('=')));
                if (!s.getValue(p).equals(state.getValue(p))) return false;
            }
            return true;
        }
    }

    static String name(World world, BlockPos pos, IBlockState state) {
        // The upper half of a tall plant does not know which one it is.
        if (state.getBlock() == Blocks.DOUBLE_PLANT && isUpper(state)) {
            IBlockState below = world.getBlockState(pos.down());
            if (below.getBlock() == Blocks.DOUBLE_PLANT) state = below;
        }
        return name(state);
    }

    private static boolean isUpper(IBlockState plant) {
        /*? if >=1.8.8 {*/return plant.getValue(BlockDoublePlant.HALF) == BlockDoublePlant.EnumBlockHalf.UPPER;/*?}*/
        /*? if =1.8 {*//*return plant.getProperties().get(BlockDoublePlant.HALF).toString().equals("upper");*//*?}*/
        /*? if <1.8 {*//*return (plant.getBlock().getMetaFromState(plant) & 8) != 0;*//*?}*/
    }

    public static String name(IBlockState state) {
        String name = NAMES.get(state);
        if (name == null) NAMES.put(state, name = find(state));
        return name;
    }

    private static String find(IBlockState state) {
        List<Row> rows = ROWS.get(state.getBlock());
        if (rows != null) for (Row r : rows) if (r.fits(state)) return r.name;
        return String.valueOf(state.getBlock().getRegistryName());
    }

    /**
     * @param id with its state if it needs one: "minecraft:oak_log[axis=x]". What this version does not know of it is left out
     * @return null if this version does not have that block
     */
    public static IBlockState state(String id) {
        if (id.indexOf(':') < 0) id = "minecraft:" + id;
        int cut = id.indexOf('[');
        String name = cut < 0 ? id : id.substring(0, cut);
        IBlockState s = STATES.get(name);
        // Some were another block in one of their states.
        for (String g : given(id)) s = STATES.getOrDefault(name + "[" + g + "]", s);
        if (s == null) return parse(id);
        for (String g : given(id)) s = with(s, g);
        return s;
    }

    /** The nearest to a later block, for those that only look different. */
    static IBlockState near(String id) {
        IBlockState s = state(id);
        return s == null && id.startsWith("minecraft:stripped_") ? state("minecraft:" + id.substring("minecraft:stripped_".length())) : s;
    }

    private static IBlockState parse(String id) {
        int cut = id.indexOf('[');
        String name = cut < 0 ? id : id.substring(0, cut);
        Block block = (Block) Block.REGISTRY.getObject(new ResourceLocation(name));
        if (block == Blocks.AIR && !name.equals("minecraft:air")) return null;
        IBlockState s = block.getDefaultState();
        for (String g : given(id)) s = with(s, g);
        return s;
    }

    private static String[] given(String id) {
        int cut = id.indexOf('[');
        return cut < 0 ? new String[0] : id.substring(cut + 1, id.lastIndexOf(']')).replace(" ", "").split(",");
    }

    private static IProperty<?> property(IBlockState s, String name) {
        return /*? if >=1.8 {*/s.getBlock().getBlockState().getProperty(name)/*?} else {*//*totelumarpinades.registries.old.States.property(s, name)*//*?}*/;
    }

    private static IBlockState with(IBlockState s, String given) {
        int e = given.indexOf('=');
        if (e < 0) return s;
        if (given.startsWith("persistent=")) {
            // It was the other way round.
            boolean falls = given.endsWith("=false");
            return with(with(s, "decayable=" + falls), "check_decay=" + falls);
        }
        IProperty<?> p = property(s, given.substring(0, e));
        return p == null ? s : with(s, p, given.substring(e + 1));
    }

    private static <T extends Comparable<T>> IBlockState with(IBlockState s, IProperty<T> p, String value) {
        T v = p.parseValue(value).orNull();
        return v == null ? s : s.withProperty(p, v);
    }
}
