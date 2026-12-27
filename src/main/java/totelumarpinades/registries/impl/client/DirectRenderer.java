//? if <1.21.9 {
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
        eye.at(e, partial, Lens.zoom(), Lens.bright(light, partial));
        // The outline of the game needs its own way of drawing. Iris hides the buffers of the game inside its own.
        boolean outlined = buffers instanceof OutlineBufferSource || Minecraft.getInstance().shouldEntityAppearGlowing(e);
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

    @Override
    protected int getSkyLightLevel(ModCreature e, BlockPos at) {
        return Creatures.sky(e, at, super.getSkyLightLevel(e, at));
    }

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
//?}
