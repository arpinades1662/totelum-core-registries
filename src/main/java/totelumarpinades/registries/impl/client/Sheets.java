//? if >=1.15 {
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
//?} else {
/*package totelumarpinades.registries.impl.client;

import com.mojang.blaze3d.platform.GlStateManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.opengl.GL11;
import totelumarpinades.registries.api.client.Brush;
import totelumarpinades.registries.api.client.ItemMesh;

import java.util.function.Consumer;

// Where the meshes of the items and of the clothes go: right to the screen.
final class Sheets implements ItemMesh.Layers {
    private final ItemStack stack;
    private final float unit;
    private final boolean cloth;

    // The size of a unit of the mesh in blocks, or 0 if it is right in front of the player. Of the clothes, both sides of everything are seen.
    Sheets(ItemStack stack, float unit, boolean cloth) {
        this.stack = stack;
        this.unit = unit;
        this.cloth = cloth;
    }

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

    @Override
    public float distance() {
        return unit == 0 ? 0 : Corners.distance(unit);
    }

    private void paint(ResourceLocation texture, boolean both, Consumer<Brush> painter) {
        Corners.begin();
        painter.accept(new Paint());
        boolean blend = GL11.glIsEnabled(GL11.GL_BLEND), cull = both && GL11.glIsEnabled(GL11.GL_CULL_FACE);
        bind(texture);
        GlStateManager.disableBlend();
        if (cull) GlStateManager.disableCull();
        GlStateManager.shadeModel(GL11.GL_SMOOTH);
        Corners.draw(true, false);
        if (stack.hasFoil()) glint();
        GlStateManager.shadeModel(GL11.GL_FLAT);
        if (cull) GlStateManager.enableCull();
        if (blend) GlStateManager.enableBlend();
    }

    // For sights, lasers and flashes: soft transparency and no shading.
    private void glow(ResourceLocation texture, Consumer<Brush> painter) {
        Corners.begin();
        painter.accept((x, y, z, u, v, nx, ny, nz) -> Corners.add(x, y, z, -1, u, v, 0, nx, ny, nz));
        boolean blend = GL11.glIsEnabled(GL11.GL_BLEND), cull = GL11.glIsEnabled(GL11.GL_CULL_FACE), lighting = GL11.glIsEnabled(GL11.GL_LIGHTING);
        int light = Corners.light();
        bind(texture);
        GlStateManager.disableLighting();
        GlStateManager.disableCull();
        GlStateManager.enableBlend();
        Corners.usualBlend();
        Corners.light(Meshes.FULL_BRIGHT);
        Corners.draw(true, false);
        Corners.light(light);
        if (!blend) GlStateManager.disableBlend();
        if (cull) GlStateManager.enableCull();
        if (lighting) GlStateManager.enableLighting();
    }

    // What has just been drawn, again and only where it is seen, as the game does with the armor.
    private static void glint() {
        // The texture goes round in fifty ticks.
        float time = System.nanoTime() / 1_000_000 % 2500 / 50f;
        boolean lighting = GL11.glIsEnabled(GL11.GL_LIGHTING);
        bind(ItemRenderer.ENCHANT_GLINT_LOCATION);
        Minecraft.getInstance().gameRenderer.resetFogColor(true);
        GlStateManager.disableLighting();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GL11.GL_SRC_COLOR, GL11.GL_ONE);
        GlStateManager.depthFunc(GL11.GL_EQUAL);
        GlStateManager.depthMask(false);
        GlStateManager.color4f(0.38f, 0.19f, 0.608f, 1);
        for (int i = 0; i < 2; i++) {
            GlStateManager.matrixMode(GL11.GL_TEXTURE);
            GlStateManager.pushMatrix();
            GlStateManager.loadIdentity();
            GlStateManager.scalef(1 / 3f, 1 / 3f, 1 / 3f);
            GlStateManager.rotatef(30 - i * 60, 0, 0, 1);
            GlStateManager.translatef(0, time * (0.001f + i * 0.003f) * 20, 0);
            GlStateManager.matrixMode(GL11.GL_MODELVIEW);
            Corners.draw(false, false);
            GlStateManager.matrixMode(GL11.GL_TEXTURE);
            GlStateManager.popMatrix();
        }
        GlStateManager.matrixMode(GL11.GL_MODELVIEW);
        GlStateManager.color4f(1, 1, 1, 1);
        GlStateManager.depthMask(true);
        GlStateManager.depthFunc(GL11.GL_LEQUAL);
        Corners.usualBlend();
        GlStateManager.disableBlend();
        if (lighting) GlStateManager.enableLighting();
        Minecraft.getInstance().gameRenderer.resetFogColor(false);
    }

    static void bind(ResourceLocation texture) {
        Minecraft.getInstance().getTextureManager().bind(texture);
    }

    // The brush of everything that does not glow.
    private static final class Paint implements Brush {
        private int color = -1;

        @Override
        public void color(int argb) {
            color = argb;
        }

        @Override
        public void vertex(float x, float y, float z, float u, float v, float nx, float ny, float nz) {
            Corners.add(x, y, z, color, u, v, 0, nx, ny, nz);
        }
    }
}
*///?}
