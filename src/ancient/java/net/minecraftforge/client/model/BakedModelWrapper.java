//? if >=1.8 {
package net.minecraftforge.client.model;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms.TransformType;
//? if >=1.9 {
import net.minecraft.client.renderer.block.model.ItemOverrideList;
//?}
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.common.model.TRSRTransformation;
import org.apache.commons.lang3.tuple.Pair;

import javax.vecmath.Matrix4f;
import java.util.List;

/** That of 1.12.2. */
public abstract class BakedModelWrapper<T extends IBakedModel> implements /*? if >=1.12 {*/IBakedModel/*?} else {*//*IPerspectiveAwareModel*//*?}*//*? if <1.9 {*/, IFlexibleBakedModel/*?}*/ {
    protected final T originalModel;

    public BakedModelWrapper(T originalModel) {
        this.originalModel = originalModel;
    }

    //? if >=1.9 {
    @Override
    public List<BakedQuad> getQuads(IBlockState state, EnumFacing side, long rand) {
        return originalModel.getQuads(state, side, rand);
    }

    @Override
    public ItemOverrideList getOverrides() {
        return originalModel.getOverrides();
    }
    //?} else {
    @Override
    @SuppressWarnings("unchecked")
    public List<BakedQuad> getFaceQuads(EnumFacing side) {
        return originalModel.getFaceQuads(side);
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<BakedQuad> getGeneralQuads() {
        return originalModel.getGeneralQuads();
    }

    @Override
    public net.minecraft.client.renderer.vertex.VertexFormat getFormat() {
        return originalModel instanceof IFlexibleBakedModel ? ((IFlexibleBakedModel) originalModel).getFormat() : net.minecraft.client.renderer.vertex.DefaultVertexFormats.ITEM;
    }
    //?}

    @Override
    public boolean isAmbientOcclusion() {
        return originalModel.isAmbientOcclusion();
    }

    @Override
    public boolean isGui3d() {
        return originalModel.isGui3d();
    }

    @Override
    public boolean isBuiltInRenderer() {
        return originalModel.isBuiltInRenderer();
    }

    @Override
    public TextureAtlasSprite getParticleTexture() {
        return originalModel.getParticleTexture();
    }

    @Override
    public ItemCameraTransforms getItemCameraTransforms() {
        return originalModel.getItemCameraTransforms();
    }

    @Override
    //? if >=1.9 {
    public Pair<? extends IBakedModel, Matrix4f> handlePerspective(TransformType type) {
    //?} else if >=1.8.8 {
    public Pair<? extends IFlexibleBakedModel, Matrix4f> handlePerspective(TransformType type) {
    //?} else {
    public Pair<IBakedModel, Matrix4f> handlePerspective(TransformType type) {
    //?}
        //? if >=1.12 {
        return originalModel.handlePerspective(type);
        //?} else if >=1.9 {
        if (originalModel instanceof IPerspectiveAwareModel) return ((IPerspectiveAwareModel) originalModel).handlePerspective(type);
        TRSRTransformation t = new TRSRTransformation(originalModel.getItemCameraTransforms().getTransform(type));
        return Pair.of(this, t.equals(TRSRTransformation.identity()) ? null : t.getMatrix());
        //?} else {
        return Pair.of(this, matrix(type));
        //?}
    }

    //? if <1.9 {
    protected Matrix4f matrix(TransformType type) {
        if (originalModel instanceof IPerspectiveAwareModel) return ((IPerspectiveAwareModel) originalModel).handlePerspective(type).getRight();
        ItemCameraTransforms all = originalModel.getItemCameraTransforms();
        // The matrices of Forge turn around a corner of the block, and the game around its middle.
        switch (type) {
            case FIRST_PERSON: return TRSRTransformation.blockCornerToCenter(new TRSRTransformation(all.firstPerson)).getMatrix();
            case THIRD_PERSON: return TRSRTransformation.blockCornerToCenter(new TRSRTransformation(all.thirdPerson)).getMatrix();
            case HEAD: return TRSRTransformation.blockCornerToCenter(new TRSRTransformation(all.head)).getMatrix();
            case GUI: return TRSRTransformation.blockCornerToCenter(new TRSRTransformation(all.gui)).getMatrix();
            /*? if >=1.8.8 {*/case GROUND: return TRSRTransformation.blockCornerToCenter(new TRSRTransformation(all.ground)).getMatrix();/*?}*/
            /*? if >=1.8.8 {*/case FIXED: return TRSRTransformation.blockCornerToCenter(new TRSRTransformation(all.fixed)).getMatrix();/*?}*/
            default: return null;
        }
    }
    //?}
}
//?}