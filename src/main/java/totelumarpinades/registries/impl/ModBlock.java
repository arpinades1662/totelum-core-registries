package totelumarpinades.registries.impl;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
//? if >=1.16 {
import net.minecraft.world.level.block.state.BlockBehaviour;
//?}
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import totelumarpinades.registries.api.BlockSpec;

import java.util.Collections;
import java.util.List;

//? if >=1.20 {
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.storage.loot.LootParams;
//?} else {
/*import net.minecraft.world.level.material.Material;
import net.minecraft.world.level.storage.loot.LootContext;
*///?}
//? if >=1.21.2 {
/*import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
*///?}

public final class ModBlock extends Block {
    private final BlockSpec spec;

    ModBlock(BlockSpec spec) {
        super(properties(spec));
        this.spec = spec;
    }

    private static BlockBehaviour.Properties properties(BlockSpec s) {
        //? if >=1.20 {
        BlockBehaviour.Properties p = BlockBehaviour.Properties.of().mapColor(color(s.kind()));
        //?} else {
        /*BlockBehaviour.Properties p = BlockBehaviour.Properties.of(material(s));
        *///?}
        //? if >=1.21.2 {
        /*p.setId(ResourceKey.create(Registries.BLOCK, Ids.of(s.modId() + ":" + s.name())));
        *///?}
        p.strength(s.hardness(), s.resistance()).friction(s.slipperiness());
        sound(p, s.kind());
        //? if >=1.16 {
        if (s.light() > 0) p.lightLevel(state -> s.light());
        if (s.isToolNeeded()) p.requiresCorrectToolForDrops();
        //?} else {
        /*light(p, s.light());
        *///?}
        //? if >=1.15
        if (s.isTransparent()) p.noOcclusion();
        //? if >=1.21.9 {
        /*if (!s.hasCollision()) p.noCollision();
        *///?} else {
        if (!s.hasCollision()) p.noCollission();
        //?}
        return p;
    }

    //? if <1.16 {
    /*// Two things that the game keeps to itself, and each loader has its way to them.
    private static void light(Block.Properties p, int light) {
        //? if fabric && <1.14.4 {
        /^((totelumarpinades.registries.mixin.BlockLooksMixin) p).totelumregistries$light(light);
        ^///?} elif fabric {
        net.fabricmc.fabric.api.block.BlockSettingsExtensions.lightLevel(p, light);
        //?} else {
        /^p.lightLevel(light);
        ^///?}
    }

    private static void noise(Block.Properties p, SoundType sound) {
        //? if fabric && <1.14.4 {
        /^((totelumarpinades.registries.mixin.BlockLooksMixin) p).totelumregistries$sound(sound);
        ^///?} elif fabric {
        net.fabricmc.fabric.api.block.BlockSettingsExtensions.sounds(p, sound);
        //?} else {
        /^p.sound(sound);
        ^///?}
    }

    // Stone and metal always asked for a tool: for those that do not, one that gives way to the hand.
    private static final java.util.Map<Material, Material> SOFT = new java.util.concurrent.ConcurrentHashMap<>();

    private static Material material(BlockSpec s) {
        Material m = material(s.kind());
        if (s.isToolNeeded() || m.isAlwaysDestroyable()) return m;
        return SOFT.computeIfAbsent(m, k -> new Material(k.getColor(), k.isLiquid(), k.isSolid(), k.blocksMotion(), k.isSolidBlocking(), true, k.isFlammable(), k.isReplaceable(), k.getPushReaction()));
    }

    // The tools do not know that other material: they dig it as the one it comes from.
    @Override
    public float getDestroyProgress(BlockState state, Player player, net.minecraft.world.level.BlockGetter level, BlockPos pos) {
        if (!SOFT.containsValue(state.getMaterial())) return super.getDestroyProgress(state, player, level, pos);
        float hard = state.getDestroySpeed(level, pos);
        Block like = spec.kind() == BlockSpec.Kind.METAL ? net.minecraft.world.level.block.Blocks.IRON_BLOCK : net.minecraft.world.level.block.Blocks.STONE;
        return hard == -1 ? 0 : player.getDestroySpeed(like.defaultBlockState()) / hard / 30;
    }
    *///?} elif <1.20 {
    /*private static Material material(BlockSpec s) {
        return material(s.kind());
    }
    *///?}
    //? if <1.15 {
    /*@Override
    public net.minecraft.world.level.BlockLayer getRenderLayer() {
        // It is asked before there is a spec.
        return spec != null && spec.isTransparent() ? net.minecraft.world.level.BlockLayer.CUTOUT : net.minecraft.world.level.BlockLayer.SOLID;
    }
    *///?}

    // From 26.4 SoundType is BlockSoundSets, and before 1.16 this goes through noise: build.gradle.kts changes the names.
    private static void sound(BlockBehaviour.Properties p, BlockSpec.Kind kind) {
        switch (kind) {
            case METAL: p.sound(SoundType.METAL); break;
            case WOOD: p.sound(SoundType.WOOD); break;
            case DIRT: p.sound(SoundType.GRAVEL); break;
            case SAND: p.sound(SoundType.SAND); break;
            case GLASS: p.sound(SoundType.GLASS); break;
            case WOOL: p.sound(SoundType.WOOL); break;
            case PLANT: p.sound(SoundType.GRASS); break;
            default: p.sound(SoundType.STONE);
        }
    }

    //? if >=1.20 {
    private static MapColor color(BlockSpec.Kind kind) {
        switch (kind) {
            case METAL: return MapColor.METAL;
            case WOOD: return MapColor.WOOD;
            case DIRT: return MapColor.DIRT;
            case SAND: return MapColor.SAND;
            case GLASS: return MapColor.NONE;
            case WOOL: return MapColor.WOOL;
            case PLANT: return MapColor.PLANT;
            default: return MapColor.STONE;
        }
    }
    //?} else {
    /*private static Material material(BlockSpec.Kind kind) {
        switch (kind) {
            case METAL: return Material.METAL;
            case WOOD: return Material.WOOD;
            case DIRT: return Material.DIRT;
            case SAND: return Material.SAND;
            case GLASS: return Material.GLASS;
            case WOOL: return Material.WOOL;
            case PLANT: return Material.PLANT;
            default: return Material.STONE;
        }
    }
    *///?}

    /** Something happens when a player uses it. */
    public boolean isUsable() {
        return spec.use() != null;
    }

    private InteractionResult click(Level level, BlockPos pos, BlockState state, Player player) {
        if (spec.use() == null) return InteractionResult.PASS;
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        return spec.use().use(new PlayerImpl(player), Refs.block(level, pos, state)) ? InteractionResult.CONSUME : InteractionResult.PASS;
    }

    //? if >=1.20.5 {
    /*@Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return click(level, pos, state, player);
    }
    *///?} else {
    @Override
    public /*? if >=1.15 {*/InteractionResult/*?} else {*//*boolean*//*?}*/ use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        return click(level, pos, state, player)/*? if <1.15 {*//* != InteractionResult.PASS*//*?}*/;
    }
    //?}

    //? if >=1.20 {
    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        return orSelf(super.getDrops(state, params));
    }
    //?} elif <1.14 {
    /*// Blocks did not have loot tables, but a mod may bring one for its own.
    @Override
    public void getDrops(BlockState state, net.minecraft.core.NonNullList<ItemStack> out, Level level, BlockPos pos, int fortune) {
        net.minecraft.resources.ResourceLocation id = Ids.of(Ids.ofBlock(this));
        net.minecraft.world.level.storage.loot.LootTable table = level.getServer().getLootTables().get(new net.minecraft.resources.ResourceLocation(id.getNamespace(), "blocks/" + id.getPath()));
        out.addAll(orSelf(table == net.minecraft.world.level.storage.loot.LootTable.EMPTY ? Collections.emptyList()
                : table.generateLootForPools(level.random, new LootContext.Builder((net.minecraft.server.level.ServerLevel) level).withPosition(pos).build())));
    }

    @Override
    protected boolean canSilkHarvest() {
        return false;
    }
    *///?} else {
    /*@Override
    public List<ItemStack> getDrops(BlockState state, LootContext.Builder params) {
        return orSelf(super.getDrops(state, params));
    }
    *///?}

    private List<ItemStack> orSelf(List<ItemStack> fromTable) {
        return fromTable.isEmpty() && spec.isDroppingSelf() ? Collections.singletonList(new ItemStack(this)) : fromTable;
    }
}