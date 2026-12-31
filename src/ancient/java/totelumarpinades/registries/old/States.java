//? if <1.8 {
package totelumarpinades.registries.old;

import com.google.common.base.Optional;
import com.google.common.collect.ImmutableMap;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;

/** The blocks with their metadata. What each one means, for those of the game, is in states.txt, with the names of 1.8. */
public final class States {
    private static final int EACH = 16;
    private static final Map<Block, State[]> ALL = new ConcurrentHashMap<>();
    /** By block: the metadata that it is placed with, and what each one is. */
    private static final Map<String, String[]> KNOWN = new HashMap<>();

    static {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(States.class.getResourceAsStream("/assets/totelumregistries/states.txt"), StandardCharsets.UTF_8))) {
            for (String l; (l = in.readLine()) != null; ) {
                String[] w = l.split(" ");
                KNOWN.put("minecraft:" + w[0], w);
            }
        } catch (IOException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private States() {
    }

    public static IBlockState of(Block block, int meta) {
        return ALL.computeIfAbsent(block, States::make)[meta & EACH - 1];
    }

    public static int meta(IBlockState state) {
        return ((State) state).meta;
    }

    /** As it is placed when nothing else is said. */
    public static IBlockState usual(Block block) {
        String[] known = KNOWN.get(String.valueOf(Block.REGISTRY.getNameForObject(block)));
        return of(block, known == null ? 0 : Integer.parseInt(known[1]));
    }

    /** Null if the block does not have it. */
    public static IProperty<?> property(IBlockState of, String name) {
        for (IProperty<?> p : of.getPropertyKeys()) if (p.getName().equals(name)) return p;
        return null;
    }

    private static State[] make(Block block) {
        State[] all = new State[EACH];
        for (int i = 0; i < EACH; i++) all[i] = new State(block, i, all);
        String[] known = KNOWN.get(String.valueOf(Block.REGISTRY.getNameForObject(block)));
        if (known == null) return all;
        Map<String, Property> properties = new HashMap<>();
        Map<Integer, Map<String, String>> values = new HashMap<>();
        for (int i = 2; i < known.length; i++) {
            int cut = known[i].indexOf(':');
            Map<String, String> of = new HashMap<>();
            for (String p : known[i].substring(cut + 1).split(",")) {
                int e = p.indexOf('=');
                of.put(p.substring(0, e), p.substring(e + 1));
                properties.computeIfAbsent(p.substring(0, e), Property::new).values.add(p.substring(e + 1));
            }
            values.put(Integer.parseInt(known[i].substring(0, cut)), of);
        }
        for (State s : all) {
            // Those that nobody places look like the usual one.
            Map<String, String> of = values.getOrDefault(s.meta, values.getOrDefault(Integer.parseInt(known[1]), values.values().iterator().next()));
            ImmutableMap.Builder<IProperty<?>, Comparable<?>> b = ImmutableMap.builder();
            of.forEach((name, value) -> b.put(properties.get(name), value));
            s.values = b.build();
            s.placed = values.containsKey(s.meta);
        }
        return all;
    }

    private static final class Property implements IProperty<String> {
        final String name;
        final TreeSet<String> values = new TreeSet<>();

        Property(String name) {
            this.name = name;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public Collection<String> getAllowedValues() {
            return values;
        }

        @Override
        public Class<String> getValueClass() {
            return String.class;
        }

        @Override
        public Optional<String> parseValue(String value) {
            return values.contains(value) ? Optional.of(value) : Optional.<String>absent();
        }

        @Override
        public String getName(String value) {
            return value;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    private static final class State implements IBlockState {
        final Block block;
        final int meta;
        private final State[] all;
        ImmutableMap<IProperty<?>, Comparable<?>> values = ImmutableMap.of();
        boolean placed;

        State(Block block, int meta, State[] all) {
            this.block = block;
            this.meta = meta;
            this.all = all;
        }

        @Override
        public Block getBlock() {
            return block;
        }

        @Override
        public Collection<IProperty<?>> getPropertyKeys() {
            return values.keySet();
        }

        @Override
        public ImmutableMap<IProperty<?>, Comparable<?>> getProperties() {
            return values;
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T extends Comparable<T>> T getValue(IProperty<T> of) {
            Object v = values.get(of);
            if (v == null) throw new IllegalArgumentException(this + " has no " + of);
            return (T) v;
        }

        /** The one that differs the least in the rest: not everything fits in a number. */
        @Override
        public <T extends Comparable<T>, V extends T> IBlockState withProperty(IProperty<T> of, V value) {
            if (value.equals(values.get(of))) return this;
            State best = this;
            int same = -1;
            for (State s : all) {
                if (!s.placed || !value.equals(s.values.get(of))) continue;
                int n = 0;
                for (Map.Entry<IProperty<?>, Comparable<?>> e : values.entrySet()) if (e.getValue().equals(s.values.get(e.getKey()))) n++;
                if (n <= same) continue;
                best = s;
                same = n;
            }
            return best;
        }

        @Override
        public Material getMaterial() {
            return block.getMaterial();
        }

        @Override
        public EnumBlockRenderType getRenderType() {
            int type = block.getRenderType();
            return type == -1 ? EnumBlockRenderType.INVISIBLE : type == 4 ? EnumBlockRenderType.LIQUID : type == 22 ? EnumBlockRenderType.ENTITYBLOCK_ANIMATED : EnumBlockRenderType.MODEL;
        }

        @Override
        public boolean isNormalCube() {
            return block.isNormalCube();
        }

        @Override
        public boolean isOpaqueCube() {
            return block.isOpaqueCube();
        }

        @Override
        public boolean isFullCube() {
            return block.isFullCube();
        }

        @Override
        public float getBlockHardness(World world, BlockPos at) {
            return block.getBlockHardness(world, at.getX(), at.getY(), at.getZ());
        }

        @Override
        public int getLightValue() {
            return block.getLightValue();
        }

        @Override
        public AxisAlignedBB getBoundingBox(IBlockAccess world, BlockPos at) {
            return OnIBlockState.getBoundingBox(this, world, at);
        }

        @Override
        public AxisAlignedBB getCollisionBoundingBox(World world, BlockPos at) {
            return OnIBlockState.getCollisionBoundingBox(this, world, at);
        }

        @Override
        public void addCollisionBoxToList(World world, BlockPos at, AxisAlignedBB where, List<AxisAlignedBB> to, Entity who, boolean alone) {
            OnIBlockState.addCollisionBoxToList(this, world, at, where, to, who, alone);
        }

        @Override
        public String toString() {
            return Block.REGISTRY.getNameForObject(block) + (values.isEmpty() ? "/" + meta : values.toString());
        }
    }
}
//?}
