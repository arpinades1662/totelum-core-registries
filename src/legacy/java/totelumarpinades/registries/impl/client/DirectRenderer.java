package totelumarpinades.registries.impl.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
//? if >=1.8 {
import net.minecraft.client.renderer.culling.ICamera;
//?}
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import totelumarpinades.registries.api.CreatureSpec;
import totelumarpinades.registries.api.client.CreatureDrawer;
import totelumarpinades.registries.api.client.CreatureView;
import totelumarpinades.registries.api.client.SkinnedMesh;
import totelumarpinades.registries.impl.ModCreature;
import totelumarpinades.registries.internal.Bending;
import totelumarpinades.registries.internal.Ovals;
import totelumarpinades.registries.internal.SkinLayers;

/** Draws the creatures. Of the living ones of the game it only takes the name tag, the red of the blows and the outline. */
final class DirectRenderer extends RenderLiving<ModCreature> {
    private static final ResourceLocation SHADOW = new ResourceLocation(Ovals.IMAGE);

    private final CreatureSpec spec;
    private final Creatures.Eye eye = new Creatures.Eye();
    private final Skins skins = new Skins();

    DirectRenderer(RenderManager manager, CreatureSpec spec) {
        super(/*? if >=1.8 {*/manager, /*?}*/new ModelBase() {
        }, 0);
        this.spec = spec;
    }

    /** Every mesh brings its own. The game does not ask, but another mod might. */
    @Override
    protected ResourceLocation getEntityTexture(ModCreature e) {
        return /*? if >=1.8 {*/TextureMap.LOCATION_MISSING_TEXTURE/*?} else {*//*new ResourceLocation("missingno")*//*?}*/;
    }

    //? if >=1.8 {
    @Override
    public boolean shouldRender(ModCreature e, ICamera camera, double x, double y, double z) {
        //? if >=1.9 {
        return !Beyond.drawn(e) && super.shouldRender(e, camera, x, y, z);
        //?} else {
        /*return !Beyond.drawn(e) && e.isInRangeToRender3d(x, y, z) && (e.ignoreFrustumCheck || camera.isBoundingBoxInFrustum(e.sight()));
        *///?}
    }
    //?}

    @Override
    public void doRender(ModCreature e, double x, double y, double z, float yaw, float partial) {
        // The game reads it after drawing.
        //? if >=1.8 {
        shadowSize = draw(e, x, y, z, partial);
        if (!renderOutlines) renderName(e, x, y, z);
        //?} else {
        /*shadowSize = Beyond.seen(e, x, y, z) ? draw(e, x, y, z, partial) : 0;
        passSpecialRender(e, x, y, z);
        *///?}
    }

    /** Returns how wide the round shadow of the game has to be. */
    private float draw(ModCreature e, double x, double y, double z, float partial) {
        CreatureDrawer d = Creatures.drawer(e);
        if (d == null || e.isInvisible()) return 0;
        int light = (int) OpenGlHelper.lastBrightnessY << 16 | (int) OpenGlHelper.lastBrightnessX;
        eye.at(e, partial, Lens.zoom(), Lens.bright(light, partial));
        //? if >=1.8 {
        if (renderOutlines) {
            setScoreTeamColor(e);
            GlStateManager.enableColorMaterial();
            GlStateManager.enableOutlineMode(getTeamColor(e));
        }
        //?}
        GlStateManager.disableCull();
        GlStateManager.disableBlend();
        GlStateManager.enableAlpha();
        GlStateManager.enableRescaleNormal();
        GlStateManager.shadeModel(GL11.GL_SMOOTH);
        skins.at(e, x, y, z, partial, light, /*? if >=1.8 {*/renderOutlines/*?} else {*//*false*//*?}*/);
        try {
            d.draw(eye.view, skins);
        } finally {
            skins.leave();
            eye.forget();
        }
        GlStateManager.shadeModel(GL11.GL_FLAT);
        GlStateManager.disableRescaleNormal();
        GlStateManager.enableCull();
        //? if >=1.8 {
        if (renderOutlines) {
            GlStateManager.disableOutlineMode();
            GlStateManager.disableColorMaterial();
            unsetScoreTeamColor();
        }
        //?}
        return skins.round() ? spec.width() * 0.55f * e.size() : 0;
    }

    /** It may be on its way: what it needs is asked for before it is seen. */
    void expect(ModCreature e) {
        CreatureDrawer d = Creatures.drawer(e);
        if (d == null) return;
        eye.at(e, 1, Lens.USUAL_ZOOM, 1);
        skins.at(e, 0, 0, 0, 1, 0, false);
        d.expect(eye.view, skins);
        skins.leave();
        eye.forget();
    }

    private final class Skins extends SkinLayers<ResourceLocation> {
        private final float[] place = new float[Bending.PLACE];
        private ModCreature who;
        private float partial;
        private int light;
        private boolean red;
        private boolean fresh;

        void at(ModCreature e, double x, double y, double z, float partial, int light, boolean outline) {
            CreatureView view = eye.view;
            who = e;
            this.partial = partial;
            this.light = light;
            red = view.hurt > 0 && view.dead < 0 && !outline;
            // Only moved: the rest is in the matrices of OpenGL.
            place[0] = place[5] = place[10] = place[15] = place[16] = place[20] = place[24] = 1;
            place[12] = (float) x;
            place[13] = (float) y;
            place[14] = (float) z;
            fresh = true;
            // The outline of the game needs its own way of drawing.
            begin(view, !outline && !Lens.shaded() && GpuSkin.works(), outline ? 0 : Shadows.strength(view.distance));
        }

        void leave() {
            GpuSkin.close();
            who = null;
            end();
        }

        @Override
        protected ResourceLocation texture(String id, boolean exact, int side) {
            return SmoothTexture.over(id, exact, side);
        }

        @Override
        protected boolean sent(SkinnedMesh mesh) {
            return GpuSkin.ready(mesh);
        }

        @Override
        protected void card(SkinnedMesh mesh, ResourceLocation texture, float[] matrices, int layers, boolean loose, int side) {
            GpuSkin.draw(mesh, texture, matrices, look, fresh, layers, loose, side, place, light, red, view.distance);
            fresh = false;
        }

        @Override
        protected void bend(SkinnedMesh mesh, ResourceLocation texture, float[] matrices, float alpha) {
            GpuSkin.close();
            Corners.begin();
            Bending.put(mesh, matrices, look, alpha, place, light, 0, (x, y, z, argb, u, v, over, lit, nx, ny, nz) -> Corners.add(x, y, z, argb, u, v, lit, nx, ny, nz));
            bindTexture(texture);
            if (alpha < 1) {
                GlStateManager.enableBlend();
                Sheets.usualBlend();
            }
            //? if >=1.8 {
            boolean mixed = red && setBrightness(who, partial, true);
            if (mixed) seeThrough();
            Corners.draw(true, true);
            if (mixed) unsetBrightness();
            //?} else {
            /*Corners.draw(true, true);
            if (red && alpha == 1) redden(who.getBrightness(partial));
            *///?}
            if (alpha < 1) GlStateManager.disableBlend();
        }

        @Override
        protected void shade(float x, float z, float along, float across, float yaw, float strength) {
            GpuSkin.close();
            float[] b = Bending.room(Ovals.ROOM);
            int n = Ovals.build(view, new Shadows(view), x, z, along, across, yaw, strength, b);
            if (n == 0) return;
            Bending.place(b, n, place);
            Corners.begin();
            for (int i = 0, k = Ovals.EXTRA; i < n * 6; i += 6, k += 3) {
                // As much over the ground as the round one of the game.
                Corners.add(b[i], b[i + 1] + 1 / 64f, b[i + 2], (int) (b[k + 2] * 255) << 24 | 0xFFFFFF, b[k], b[k + 1], light, b[i + 3], b[i + 4], b[i + 5]);
            }
            bindTexture(SHADOW);
            GlStateManager.disableLighting();
            GlStateManager.disableAlpha();
            GlStateManager.depthMask(false);
            GlStateManager.enableBlend();
            Sheets.usualBlend();
            Corners.draw(true, true);
            GlStateManager.disableBlend();
            GlStateManager.depthMask(true);
            GlStateManager.enableAlpha();
            GlStateManager.enableLighting();
        }
    }

    //? if <1.8 {
    /*// What has just been drawn, again and only where it is seen: this version has its red over everything, and not mixed with the texture.
    private static void redden(float bright) {
        GlStateManager.setActiveTexture(OpenGlHelper.lightmapTexUnit);
        GlStateManager.disableTexture2D();
        GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
        GlStateManager.disableTexture2D();
        GlStateManager.disableAlpha();
        GlStateManager.enableBlend();
        Sheets.usualBlend();
        GlStateManager.depthFunc(GL11.GL_EQUAL);
        GlStateManager.color(bright, 0, 0, 0.4f);
        Corners.draw(false, false);
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.depthFunc(GL11.GL_LEQUAL);
        GlStateManager.disableBlend();
        GlStateManager.enableAlpha();
        GlStateManager.enableTexture2D();
        GlStateManager.setActiveTexture(OpenGlHelper.lightmapTexUnit);
        GlStateManager.enableTexture2D();
        GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
    }
    *///?}

    //? if >=1.8 {
    /** With its red, the game takes how solid something is only from its texture: what goes faintly over the skin would jump out with every blow. */
    private static void seeThrough() {
        GlStateManager.glTexEnvi(GL11.GL_TEXTURE_ENV, OpenGlHelper.GL_COMBINE_ALPHA, GL11.GL_MODULATE);
        GlStateManager.glTexEnvi(GL11.GL_TEXTURE_ENV, OpenGlHelper.GL_SOURCE1_ALPHA, OpenGlHelper.GL_PRIMARY_COLOR);
        GlStateManager.glTexEnvi(GL11.GL_TEXTURE_ENV, OpenGlHelper.GL_OPERAND1_ALPHA, GL11.GL_SRC_ALPHA);
    }
    //?}
}
