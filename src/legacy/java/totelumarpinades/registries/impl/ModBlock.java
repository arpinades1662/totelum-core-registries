package totelumarpinades.registries.impl;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import totelumarpinades.registries.api.BlockSpec;

import java.util.Random;

public final class ModBlock extends Block {
    private final BlockSpec spec;

    ModBlock(BlockSpec spec) {
        super(material(spec.kind()));
        this.spec = spec;
        setTranslationKey(spec.modId() + "." + spec.name());
        if (spec.hardness() < 0) setBlockUnbreakable();
        else setHardness(spec.hardness());
        // 1.12.2 multiplies by 3 on save and divides by 5 on read.
        setResistance(spec.resistance() * 5F / 3F);
        setLightLevel(spec.light() / 15F);
        setDefaultSlipperiness(spec.slipperiness());
        setSoundType(sound(spec.kind()));
        if (spec.isToolNeeded()) setHarvestLevel(tool(spec.kind()), 0);
        if (spec.isTransparent()) {
            // The parent constructor ran before spec existed and took the block as opaque.
            fullBlock = false;
            setLightOpacity(0);
        }
    }

    private static Material material(BlockSpec.Kind kind) {
        switch (kind) {
            case METAL: return Material.IRON;
            case WOOD: return Material.WOOD;
            case DIRT: return Material.GROUND;
            case SAND: return Material.SAND;
            case GLASS: return Material.GLASS;
            case WOOL: return Material.CLOTH;
            case PLANT: return Material.PLANTS;
            default: return Material.ROCK;
        }
    }

    private static SoundType sound(BlockSpec.Kind kind) {
        switch (kind) {
            case METAL: return SoundType.METAL;
            case WOOD: return SoundType.WOOD;
            case DIRT: return SoundType.GROUND;
            case SAND: return SoundType.SAND;
            case GLASS: return SoundType.GLASS;
            case WOOL: return SoundType.CLOTH;
            case PLANT: return SoundType.PLANT;
            default: return SoundType.STONE;
        }
    }

    private static String tool(BlockSpec.Kind kind) {
        switch (kind) {
            case WOOD: return "axe";
            case DIRT:
            case SAND: return "shovel";
            default: return "pickaxe";
        }
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand,
                                    EnumFacing side, float x, float y, float z) {
        if (spec.use() == null || hand != EnumHand.MAIN_HAND) return false;
        return world.isRemote || spec.use().use(new PlayerImpl(player), Hooks.ref(world, pos, state));
    }

    /** Something happens when a player uses it. */
    public boolean isUsable() {
        return spec.use() != null;
    }

    @Override
    public int quantityDropped(Random random) {
        return spec.isDroppingSelf() ? 1 : 0;
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) {
        return spec.hasCollision() ? super.getCollisionBoundingBox(state, world, pos) : NULL_AABB;
    }

    @Override
    public boolean isOpaqueCube(IBlockState state) {
        return spec == null || !spec.isTransparent();
    }

    @Override
    public boolean isFullCube(IBlockState state) {
        return spec == null || !spec.isTransparent();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public BlockRenderLayer getRenderLayer() {
        return spec.isTransparent() ? BlockRenderLayer.CUTOUT : BlockRenderLayer.SOLID;
    }
}