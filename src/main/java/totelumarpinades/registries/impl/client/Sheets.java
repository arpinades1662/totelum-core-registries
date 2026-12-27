package totelumarpinades.registries.impl.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import totelumarpinades.registries.api.client.Brush;
import totelumarpinades.registries.api.client.ItemMesh;

import java.util.function.Consumer;

//? if >=1.21.9 {
/*import net.minecraft.client.renderer.SubmitNodeCollector;
*///?} else {
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
//?}
//? if >=1.21.11 {
/*import net.minecraft.client.renderer.rendertype.RenderType;
*///?} else {
import net.minecraft.client.renderer.RenderType;
//?}

/** Where the meshes of the items and of the clothes go: up to 1.21.8 they are drawn right away, and from 1.21.9 on when the game gets to them. */
public final class Sheets {
    //? if >=1.21.9 {
    /*private final SubmitNodeCollector to;

    public Sheets(SubmitNodeCollector to) {
        this.to = to;
    }
    *///?} else {
    private final MultiBufferSource to;

    public Sheets(MultiBufferSource to) {
        this.to = to;
    }
    //?}

    /**
     * @param shiny it is enchanted
     * @param unit  size of a unit of the mesh in blocks, or 0 if it is right in front of the player
     * @param cloth both sides of everything are seen
     */
    ItemMesh.Layers layers(ItemStack stack, boolean shiny, PoseStack pose, int light, int overlay, float unit, boolean cloth) {
        PoseStack.Pose here = pose.last();
        return new ItemMesh.Layers() {
            @Override
            public void draw(String texture, boolean glowing, Consumer<Brush> painter) {
                if (glowing) glow(Meshes.texture(stack, texture), painter);
                else if (cloth) drawBothSides(texture, painter);
                else paint(Meshes.texture(stack, texture), false, painter);
            }

            @Override
            public void drawBothSides(String texture, Consumer<Brush> painter) {
                paint(Meshes.smooth(stack, texture), true, painter);
            }

            private void glow(ResourceLocation texture, Consumer<Brush> painter) {
                //? if >=1.21.9 {
                /*to.submitCustomGeometry(pose, Types.glow(texture), (at, out) -> painter.accept(Meshes.glow(at, out)));
                *///?} else {
                painter.accept(Meshes.glow(here, to.getBuffer(Types.glow(texture))));
                //?}
            }

            private void paint(ResourceLocation texture, boolean both, Consumer<Brush> painter) {
                RenderType type = both ? Types.both(texture) : Types.solid(texture);
                //? if >=1.21.9 {
                /*to.submitCustomGeometry(pose, type, (at, out) -> painter.accept(Meshes.brush(at, out, light, overlay)));
                if (shiny) to.order(1).submitCustomGeometry(pose, Types.shine(), (at, out) -> painter.accept(Meshes.brush(at, out, light, overlay)));
                *///?} else {
                painter.accept(Meshes.brush(here, ItemRenderer.getFoilBuffer(to, type, false, shiny), light, overlay));
                //?}
            }

            @Override
            public float distance() {
                return unit == 0 ? 0 : Meshes.distance(here, unit);
            }
        };
    }
}
