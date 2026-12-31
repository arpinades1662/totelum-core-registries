package totelumarpinades.registries.impl;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
/*? if >=1.8 {*/import net.minecraft.util.BlockRenderLayer;/*?}*/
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
    //? if >=1.11 {
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand,
                                    EnumFacing side, float x, float y, float z) {
    //?} else if >=1.9 {
    /*public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, net.minecraft.item.ItemStack held,
                                    EnumFacing side, float x, float y, float z) {
    *///?} else if >=1.8 {
    /*public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumFacing side, float x, float y, float z) {
        EnumHand hand = EnumHand.MAIN_HAND;
    *///?} else {
    /*public boolean onBlockActivated(World world, int bx, int by, int bz, EntityPlayer player, int side, float x, float y, float z) {
        EnumHand hand = EnumHand.MAIN_HAND;
        BlockPos pos = new BlockPos(bx, by, bz);
        IBlockState state = world.getBlockState(pos);
    *///?}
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
    //? if >=1.9 {
    public AxisAlignedBB getCollisionBoundingBox(IBlockState state, /*? if >=1.11 {*/IBlockAccess/*?} else {*//*World*//*?}*/ world, BlockPos pos) {
        return spec.hasCollision() ? super.getCollisionBoundingBox(state, world, pos) : NULL_AABB;
    }
    //?} else if <1.8 {
    /*public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        return spec.hasCollision() ? super.getCollisionBoundingBoxFromPool(world, x, y, z) : null;
    }
    *///?} else {
    /*// The names of this one and of the one for the outline were the other way round.
    public AxisAlignedBB getSelectedBoundingBox(World world, BlockPos pos, IBlockState state) {
        return spec.hasCollision() ? super.getSelectedBoundingBox(world, pos, state) : null;
    }
    *///?}

    @Override
    public boolean isOpaqueCube(/*? if >=1.9 {*/IBlockState state/*?}*/) {
        return spec == null || !spec.isTransparent();
    }

    @Override
    public boolean isFullCube(/*? if >=1.9 {*/IBlockState state/*?}*/) {
        return spec == null || !spec.isTransparent();
    }

    //? if >=1.8 {
    @Override
    @SideOnly(Side.CLIENT)
    public BlockRenderLayer getRenderLayer() {
        return spec.isTransparent() ? BlockRenderLayer.CUTOUT : BlockRenderLayer.SOLID;
    }
    //?} else {
    /*// What it looks like is in the files of the later versions, which this one does not read.
    @Override
    @SideOnly(Side.CLIENT)
    public int getRenderType() {
        return totelumarpinades.registries.impl.client.Shapes.TYPE;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(net.minecraft.client.renderer.texture.IIconRegister to) {
        totelumarpinades.registries.impl.client.Shapes.stitch(this, to);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public net.minecraft.util.IIcon getIcon(int side, int meta) {
        return totelumarpinades.registries.impl.client.Shapes.icon(this, side, meta);
    }
    *///?}
}