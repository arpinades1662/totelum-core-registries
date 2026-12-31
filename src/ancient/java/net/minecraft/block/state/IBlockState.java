//? if <1.8 {
package net.minecraft.block.state;

import com.google.common.collect.ImmutableMap;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.entity.Entity;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Collection;
import java.util.List;

/** A block and its metadata, which is all that there is. They come from {@link totelumarpinades.registries.old.States}, and there is only one of each. */
public interface IBlockState {
    Block getBlock();

    /** With the names that they were given in 1.8. Empty if its metadata says nothing. */
    Collection<IProperty<?>> getPropertyKeys();

    ImmutableMap<IProperty<?>, Comparable<?>> getProperties();

    <T extends Comparable<T>> T getValue(IProperty<T> of);

    <T extends Comparable<T>, V extends T> IBlockState withProperty(IProperty<T> of, V value);

    Material getMaterial();

    EnumBlockRenderType getRenderType();

    boolean isNormalCube();

    boolean isOpaqueCube();

    boolean isFullCube();

    float getBlockHardness(World world, BlockPos at);

    int getLightValue();

    /** Both from the corner of the block. */
    AxisAlignedBB getBoundingBox(IBlockAccess world, BlockPos at);

    /** Null if it is walked through. */
    AxisAlignedBB getCollisionBoundingBox(World world, BlockPos at);

    void addCollisionBoxToList(World world, BlockPos at, AxisAlignedBB where, List<AxisAlignedBB> to, Entity who, boolean alone);
}
//?}
