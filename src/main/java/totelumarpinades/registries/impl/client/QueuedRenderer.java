//? if >=1.21.9 {
/*package totelumarpinades.registries.impl.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;
import totelumarpinades.registries.api.CreatureSpec;
import totelumarpinades.registries.api.client.CreatureDrawer;
import totelumarpinades.registries.api.client.CreatureLook;
import totelumarpinades.registries.api.client.SkinnedMesh;
import totelumarpinades.registries.impl.Ids;
import totelumarpinades.registries.impl.ModCreature;
import totelumarpinades.registries.internal.Bending;
import totelumarpinades.registries.internal.Ovals;
import totelumarpinades.registries.internal.ShaderPacks;
import totelumarpinades.registries.internal.SkinLayers;

import java.util.ArrayList;
import java.util.List;

//? if >=26.2 {
/^import net.minecraft.client.renderer.SubmitNodeCollection;
^///?}
//? if >=26.1 {
/^import net.minecraft.client.renderer.state.level.CameraRenderState;
^///?} else {
import net.minecraft.client.renderer.state.CameraRenderState;
//?}

// Notes down the creatures while the game looks at the world, and hands them over when it draws: since 1.21.9 it does each thing
// on its own. By then the arrays of the drawer already hold another creature, so each mesh keeps a copy of what it needs.
final class QueuedRenderer extends EntityRenderer<ModCreature, QueuedRenderer.State> implements Creatures.Host {
    static final class State extends EntityRenderState {
        private final List<Piece> pieces = new ArrayList<>();
        // How wide the round shadow of the game has to be.
        private float round;
    }

    private static final ResourceLocation SHADOW = Ids.of(Ovals.IMAGE);

    private final CreatureSpec spec;
    private final Creatures.Eye eye = new Creatures.Eye();
    private final Skins skins = new Skins();

    QueuedRenderer(EntityRendererProvider.Context c, CreatureSpec spec) {
        super(c);
        this.spec = spec;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(ModCreature e, State s, float partial) {
        super.extractRenderState(e, s, partial);
        s.pieces.clear();
        s.round = 0;
        CreatureDrawer d = Creatures.drawer(e);
        if (d == null || e.isInvisible()) return;
        eye.at(e, partial, Lens.zoom(), Lens.bright(s.lightCoords, partial));
        skins.at(s, eye);
        d.draw(eye.view, skins);
        skins.leave();
        eye.forget();
        if (skins.round()) s.round = spec.width() * 0.55f * e.size();
    }

    @Override
    protected float getShadowRadius(State s) {
        return s.round;
    }

    @Override
    public void submit(State s, PoseStack pose, SubmitNodeCollector nodes, CameraRenderState camera) {
        for (Piece p : s.pieces) p.submit(pose, nodes);
        super.submit(s, pose, nodes, camera);
    }

    //? if >=26.3 {
    /^@Override
    protected AABB getBoundingBoxForCulling(ModCreature e, float partial) {
        return e.sight();
    }
    ^///?} else {
    @Override
    protected AABB getBoundingBoxForCulling(ModCreature e) {
        return e.sight();
    }
    //?}

    @Override
    protected int getSkyLightLevel(ModCreature e, BlockPos at) {
        return Creatures.sky(e, at, super.getSkyLightLevel(e, at));
    }

    @Override
    public void expect(ModCreature e) {
        CreatureDrawer d = Creatures.drawer(e);
        if (d == null) return;
        eye.at(e, 1, Lens.USUAL_ZOOM, 1);
        skins.at(null, eye);
        d.expect(eye.view, skins);
        skins.leave();
        eye.forget();
    }

    // Something that waits to be drawn.
    private interface Piece {
        void submit(PoseStack pose, SubmitNodeCollector nodes);
    }

    private static final class Skins extends SkinLayers<ResourceLocation> {
        private State to;
        private List<GpuSkin.Sheet> sheets;
        private int overlay;
        // Most meshes of a creature share the bones and the look: one copy is enough.
        private float[] bones;
        private float[] kept;

        void at(State to, Creatures.Eye eye) {
            this.to = to;
            overlay = OverlayTexture.pack(0f, eye.view.hurt > 0 && eye.view.dead < 0);
            bones = kept = null;
            // The outline of the game needs its own way of drawing.
            begin(eye.view, (to == null || to.outlineColor == 0) && !ShaderPacks.inUse() && GpuSkin.works(), Shadows.strength(eye.view.distance));
        }

        void leave() {
            to = null;
            sheets = null;
            bones = kept = null;
            end();
        }

        private float[] keep(float[] matrices, SkinnedMesh mesh) {
            int size = mesh.bones * SkinnedMesh.MATRIX;
            if (matrices != bones || kept.length < size) kept = java.util.Arrays.copyOf(bones = matrices, matrices.length);
            return kept;
        }

        @Override
        protected ResourceLocation texture(String id, boolean exact, int side) {
            return SmoothTexture.over(id, exact, side);
        }

        @Override
        protected boolean sent(SkinnedMesh mesh) {
            return GpuSkin.ready(mesh);
        }

        // All the meshes of a creature go together: the game only has to be got ready once.
        @Override
        protected void card(SkinnedMesh mesh, ResourceLocation texture, float[] matrices, int layers, boolean loose, int side) {
            CreatureLook how = new CreatureLook();
            how.copy(look);
            if (sheets == null) {
                List<GpuSkin.Sheet> all = sheets = new ArrayList<>();
                int light = to.lightCoords, over = overlay;
                //? if >=26.2 {
                /^to.pieces.add((pose, nodes) -> {
                    if (nodes.order(0) instanceof SubmitNodeCollection own) {
                        own.solid.submit(new DeviceSkin.Node(all, Poses.read(pose.last(), Poses.room()), light, over));
                        return;
                    }
                    // Another mod has put something in between, that only knows the ways of the game.
                    for (GpuSkin.Sheet s : all) nodes.submitCustomGeometry(pose, Types.both(s.texture()), (at, out) -> put(s.mesh(), s.matrices(), s.look(), 1, at, light, over, 0, out));
                });
                ^///?} else {
                to.pieces.add((pose, nodes) -> nodes.submitCustomGeometry(pose, Types.both(texture), (at, out) -> {
                    float[] place = Poses.read(at, Poses.room());
                    try {
                        for (GpuSkin.Sheet s : all) GpuSkin.draw(s.mesh(), s.texture(), s.matrices(), s.look(), s == all.get(0), s.layers(), s.loose(), s.side(), place, light, over);
                    } finally {
                        GpuSkin.close();
                    }
                }));
                //?}
            }
            sheets.add(new GpuSkin.Sheet(mesh, texture, keep(matrices, mesh), how, layers, loose, side));
        }

        @Override
        protected void bend(SkinnedMesh mesh, ResourceLocation texture, float[] matrices, float alpha) {
            float[] own = keep(matrices, mesh);
            CreatureLook how = new CreatureLook();
            how.copy(look);
            int light = to.lightCoords, over = overlay, outline = to.outlineColor;
            // What goes over the skin, in the order that it was asked for.
            int order = alpha == 1 ? 0 : 1 + to.pieces.size();
            to.pieces.add((pose, nodes) -> {
                nodes.order(order).submitCustomGeometry(pose, alpha == 1 ? Types.both(texture) : Types.clear(texture), (at, out) -> put(mesh, own, how, alpha, at, light, over, 0, out));
                if (outline != 0 && alpha == 1) nodes.submitCustomGeometry(pose, Types.outline(texture), (at, out) -> put(mesh, own, how, alpha, at, light, over, outline, out));
            });
        }

        private static void put(SkinnedMesh mesh, float[] matrices, CreatureLook look, float alpha, PoseStack.Pose at, int light, int overlay, int color, VertexConsumer out) {
            Bending.put(mesh, matrices, look, alpha, Poses.read(at, Poses.room()), light, overlay,
                    (x, y, z, argb, u, v, over, lit, nx, ny, nz) -> out.addVertex(x, y, z, color == 0 ? argb : color, u, v, over, lit, nx, ny, nz));
        }

        @Override
        protected void shade(float x, float z, float along, float across, float yaw, float strength) {
            float[] b = Bending.room(Ovals.ROOM);
            int n = Ovals.build(view, new Shadows(view), x, z, along, across, yaw, strength, b);
            if (n == 0) return;
            float[] place = java.util.Arrays.copyOf(b, n * 6), look = java.util.Arrays.copyOfRange(b, Ovals.EXTRA, Ovals.EXTRA + n * 3);
            to.pieces.add((pose, nodes) -> nodes.submitCustomGeometry(pose, Types.shadow(SHADOW), (at, out) -> {
                Bending.place(place, n, Poses.read(at, Poses.room()));
                for (int i = 0, k = 0; i < n * 6; i += 6, k += 3) {
                    out.addVertex(place[i], place[i + 1], place[i + 2], (int) (look[k + 2] * 255) << 24 | 0xFFFFFF, look[k], look[k + 1], OverlayTexture.NO_OVERLAY, Meshes.FULL_BRIGHT, place[i + 3], place[i + 4], place[i + 5]);
                }
            }));
        }
    }
}
*///?}
