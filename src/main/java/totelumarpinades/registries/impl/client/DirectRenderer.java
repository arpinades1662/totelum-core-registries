//? if >=1.15 && <1.21.9 {
package totelumarpinades.registries.impl.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.OutlineBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import totelumarpinades.registries.api.CreatureSpec;
import totelumarpinades.registries.api.client.CreatureDrawer;
import totelumarpinades.registries.api.client.CreatureView;
import totelumarpinades.registries.api.client.SkinnedMesh;
import totelumarpinades.registries.impl.Ids;
import totelumarpinades.registries.impl.ModCreature;
import totelumarpinades.registries.internal.Bending;
import totelumarpinades.registries.internal.Ovals;
import totelumarpinades.registries.internal.ShaderPacks;
import totelumarpinades.registries.internal.SkinLayers;

//? if >=1.17 {
import net.minecraft.client.renderer.entity.EntityRendererProvider;
//?} else {
/*import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
*///?}
//? if >=1.21.2 {
/*import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.phys.AABB;

import java.lang.ref.WeakReference;
*///?} else {
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
//?}

/** Draws the creatures when the game asks for them: up to 1.21.8, whatever is asked to be drawn is drawn. */
//? if >=1.21.2 {
/*final class DirectRenderer extends EntityRenderer<ModCreature, DirectRenderer.State> implements Creatures.Host {
    static final class State extends EntityRenderState {
        // The game may draw it later, or more than once, and keeps it: with the creature itself, a whole world would stay in memory.
        WeakReference<ModCreature> creature;
        float partial;
    }

*///?} else {
final class DirectRenderer extends EntityRenderer<ModCreature> implements Creatures.Host {
//?}
    private static final ResourceLocation SHADOW = Ids.of(Ovals.IMAGE);

    private final CreatureSpec spec;
    private final Creatures.Eye eye = new Creatures.Eye();
    private final Skins skins = new Skins();

    //? if >=1.17 {
    DirectRenderer(EntityRendererProvider.Context c, CreatureSpec spec) {
        super(c);
        this.spec = spec;
    }
    //?} else {
    /*DirectRenderer(EntityRenderDispatcher c, CreatureSpec spec) {
        super(c);
        this.spec = spec;
    }
    *///?}

    //? if >=1.21.2 {
    /*@Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(ModCreature e, State s, float partial) {
        super.extractRenderState(e, s, partial);
        if (s.creature == null || s.creature.get() != e) s.creature = new WeakReference<>(e);
        s.partial = partial;
    }

    @Override
    public void render(State s, PoseStack pose, MultiBufferSource buffers, int light) {
        ModCreature e = s.creature == null ? null : s.creature.get();
        // The game reads it after drawing.
        shadowRadius = e == null ? 0 : draw(e, s.partial, pose, buffers, light);
        super.render(s, pose, buffers, light);
    }

    @Override
    protected AABB getBoundingBoxForCulling(ModCreature e) {
        return e.sight();
    }
    *///?} else {
    @Override
    public ResourceLocation getTextureLocation(ModCreature e) {
        // Every mesh brings its own. The game does not ask, but another mod might.
        return MissingTextureAtlasSprite.getLocation();
    }

    @Override
    public void render(ModCreature e, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        // The game reads it after drawing.
        shadowRadius = draw(e, partial, pose, buffers, light);
        super.render(e, yaw, partial, pose, buffers, light);
    }
    //?}

    /** Returns how wide the round shadow of the game has to be. */
    private float draw(ModCreature e, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        CreatureDrawer d = Creatures.drawer(e);
        if (d == null || e.isInvisible()) return 0;
        CreatureView view = eye.view;
        //? if <1.16 {
        /*// The game does not ask here how much of the sky it sees.
        light = light & 0xFFFF | Creatures.sky(e, new BlockPos(e.getEyePosition(partial)), light >> 20) << 20;
        *///?}
        eye.at(e, partial, Lens.zoom(), Lens.bright(light, partial));
        // The outline of the game needs its own way of drawing. Iris hides the buffers of the game inside its own.
        boolean outlined = buffers instanceof OutlineBufferSource || /*? if >=1.16 {*/Minecraft.getInstance().shouldEntityAppearGlowing(e)/*?} else {*//*e.isGlowing()*//*?}*/;
        skins.at(pose.last(), buffers, outlined, light, OverlayTexture.pack(0f, view.hurt > 0 && view.dead < 0), view);
        try {
            d.draw(view, skins);
        } finally {
            GpuSkin.close();
            skins.leave();
            eye.forget();
        }
        return skins.round() ? spec.width() * 0.55f * e.size() : 0;
    }

    //? if >=1.16 {
    @Override
    protected int getSkyLightLevel(ModCreature e, BlockPos at) {
        return Creatures.sky(e, at, super.getSkyLightLevel(e, at));
    }
    //?}

    @Override
    public void expect(ModCreature e) {
        CreatureDrawer d = Creatures.drawer(e);
        if (d == null) return;
        eye.at(e, 1, Lens.USUAL_ZOOM, 1);
        skins.at(null, null, false, 0, 0, eye.view);
        d.expect(eye.view, skins);
        skins.leave();
        eye.forget();
    }

    private static final class Skins extends SkinLayers<ResourceLocation> {
        private final float[] place = Poses.room();
        private MultiBufferSource buffers;
        private int light;
        private int overlay;
        private boolean fresh;

        void at(PoseStack.Pose pose, MultiBufferSource buffers, boolean outlined, int light, int overlay, CreatureView view) {
            if (pose != null) Poses.read(pose, place);
            this.buffers = buffers;
            this.light = light;
            this.overlay = overlay;
            fresh = true;
            begin(view, !outlined && !ShaderPacks.inUse() && GpuSkin.works(), Shadows.strength(view.distance));
        }

        void leave() {
            buffers = null;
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
            GpuSkin.draw(mesh, texture, matrices, look, fresh, layers, loose, side, place, light, overlay);
            fresh = false;
        }

        @Override
        protected void bend(SkinnedMesh mesh, ResourceLocation texture, float[] matrices, float alpha) {
            GpuSkin.close();
            VertexConsumer out = buffers.getBuffer(alpha == 1 ? Types.both(texture) : Types.clear(texture));
            Bending.put(mesh, matrices, look, alpha, place, light, overlay, (x, y, z, argb, u, v, over, lit, nx, ny, nz) -> Meshes.corner(out, x, y, z, argb, u, v, over, lit, nx, ny, nz));
        }

        @Override
        protected void shade(float x, float z, float along, float across, float yaw, float strength) {
            GpuSkin.close();
            float[] b = Bending.room(Ovals.ROOM);
            int n = Ovals.build(view, new Shadows(view), x, z, along, across, yaw, strength, b);
            if (n == 0) return;
            Bending.place(b, n, place);
            VertexConsumer out = buffers.getBuffer(Types.shadow(SHADOW));
            for (int i = 0, k = Ovals.EXTRA; i < n * 6; i += 6, k += 3) {
                Meshes.corner(out, b[i], b[i + 1], b[i + 2], (int) (b[k + 2] * 255) << 24 | 0xFFFFFF, b[k], b[k + 1], OverlayTexture.NO_OVERLAY, Meshes.FULL_BRIGHT, b[i + 3], b[i + 4], b[i + 5]);
            }
        }
    }
}
//?} elif <1.15 {
/*package totelumarpinades.registries.impl.client;

import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.opengl.GL11;
import totelumarpinades.registries.api.client.CreatureDrawer;
import totelumarpinades.registries.api.client.CreatureView;
import totelumarpinades.registries.api.client.SkinnedMesh;
import totelumarpinades.registries.impl.Ids;
import totelumarpinades.registries.impl.ModCreature;
import totelumarpinades.registries.internal.Bending;
import totelumarpinades.registries.internal.Ovals;
import totelumarpinades.registries.internal.ShaderPacks;
import totelumarpinades.registries.internal.SkinLayers;

// Draws the creatures. Of the living ones of the game it only takes the name tag, the red of the blows and the outline.
final class DirectRenderer extends MobRenderer<ModCreature, EntityModel<ModCreature>> implements Creatures.Host {
    private static final ResourceLocation SHADOW = Ids.of(Ovals.IMAGE);

    private final Creatures.Eye eye = new Creatures.Eye();
    private final Skins skins = new Skins();

    DirectRenderer(EntityRenderDispatcher all) {
        super(all, new EntityModel<ModCreature>() {
        }, 0);
    }

    // Every mesh brings its own. The game does not ask, but another mod might.
    @Override
    public ResourceLocation getTextureLocation(ModCreature e) {
        return MissingTextureAtlasSprite.getLocation();
    }

    @Override
    public void render(ModCreature e, double x, double y, double z, float yaw, float partial) {
        // The game reads it after drawing.
        shadowRadius = draw(e, x, y, z, partial);
        if (!solidRender) renderName(e, x, y, z);
    }

    // Returns how wide the round shadow of the game has to be.
    private float draw(ModCreature e, double x, double y, double z, float partial) {
        CreatureDrawer d = Creatures.drawer(e);
        if (d == null || e.isInvisible()) return 0;
        int light = Corners.light();
        light = light & 0xFFFF | Creatures.sky(e, new BlockPos(e.getEyePosition(partial)), light >> 20) << 20;
        eye.at(e, partial, Lens.zoom(), Lens.bright(light, partial));
        if (solidRender) {
            GlStateManager.enableColorMaterial();
            GlStateManager.setupSolidRenderingTextureCombine(getTeamColor(e));
        }
        GlStateManager.disableCull();
        GlStateManager.disableBlend();
        GlStateManager.enableAlphaTest();
        GlStateManager.enableRescaleNormal();
        GlStateManager.shadeModel(GL11.GL_SMOOTH);
        skins.at(e, x, y, z, partial, light, solidRender);
        try {
            d.draw(eye.view, skins);
        } finally {
            skins.leave();
            eye.forget();
        }
        GlStateManager.shadeModel(GL11.GL_FLAT);
        GlStateManager.disableRescaleNormal();
        GlStateManager.enableCull();
        if (solidRender) {
            GlStateManager.tearDownSolidRenderingTextureCombine();
            GlStateManager.disableColorMaterial();
        }
        return skins.round() ? e.spec().width() * 0.55f * e.size() : 0;
    }

    // It may be on its way: what it needs is asked for before it is seen.
    @Override
    public void expect(ModCreature e) {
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
            begin(view, !outline && !ShaderPacks.inUse() && GpuSkin.works(), outline ? 0 : Shadows.strength(view.distance));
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
            GpuSkin.draw(mesh, texture, matrices, look, fresh, layers, loose, side, place, light, red ? 1 : 0);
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
                Corners.usualBlend();
            }
            boolean mixed = red && setupOverlayColor(who, partial, true);
            if (mixed) seeThrough();
            Corners.draw(true, true);
            if (mixed) teardownOverlayColor();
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
            GlStateManager.disableAlphaTest();
            GlStateManager.depthMask(false);
            GlStateManager.enableBlend();
            Corners.usualBlend();
            Corners.draw(true, true);
            GlStateManager.disableBlend();
            GlStateManager.depthMask(true);
            GlStateManager.enableAlphaTest();
            GlStateManager.enableLighting();
        }
    }

    // With its red, the game takes how solid something is only from its texture: what goes faintly over the skin would jump out with every blow.
    private static void seeThrough() {
        GlStateManager.texEnv(GL11.GL_TEXTURE_ENV, GLX.GL_COMBINE_ALPHA, GL11.GL_MODULATE);
        GlStateManager.texEnv(GL11.GL_TEXTURE_ENV, GLX.GL_SOURCE1_ALPHA, GLX.GL_PRIMARY_COLOR);
        GlStateManager.texEnv(GL11.GL_TEXTURE_ENV, GLX.GL_OPERAND1_ALPHA, GL11.GL_SRC_ALPHA);
    }
}
*///?}
