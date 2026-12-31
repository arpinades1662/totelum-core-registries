package totelumarpinades.registries.impl.client;

//? if >=1.15 {
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.texture.OverlayTexture;
//?}
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import totelumarpinades.registries.api.client.Puff;
import totelumarpinades.registries.internal.PuffField;
import totelumarpinades.registries.internal.ShaderPacks;

//? if >=1.21.2 {
/*import net.minecraft.server.level.ParticleStatus;
*///?} else {
import net.minecraft.client.ParticleStatus;
//?}
//? if <1.15 {
/*import com.mojang.blaze3d.platform.GlStateManager;
import org.lwjgl.opengl.GL11;
*///?}
//? if >=1.15 && <1.21.9 {
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.world.phys.AABB;
//?}
//? if >=1.15 && <26.2 {
import net.minecraft.client.renderer.MultiBufferSource;
//?}
//? if >=1.21.11 {
/*import net.minecraft.client.renderer.rendertype.RenderType;
*///?} elif >=1.15 {
import net.minecraft.client.renderer.RenderType;
//?}
//? if >=1.21.9 {
/*import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
//? if >=26.1 {
/^import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.ParticleGroupRenderState;
import net.minecraft.client.renderer.state.level.ParticlesRenderState;
^///?} else {
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.state.ParticleGroupRenderState;
import net.minecraft.client.renderer.state.ParticlesRenderState;
//?}
*///?}
//? if >=26.2 {
/*import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.feature.CustomFeatureRenderer;
*///?} elif >=26.1 {
/*import com.mojang.blaze3d.systems.RenderPass;
import net.minecraft.client.renderer.feature.ParticleFeatureRenderer;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.client.renderer.texture.TextureManager;
*///?}

/** Every {@link Puff}, all of them at once, among the particles of the game: after everything solid and after the water. */
public final class Puffs {
    private static final String IMAGE = "totelumregistries:textures/misc/puffs.png";
    private static final PuffField FIELD = new PuffField();
    private static float[] bent = new float[0];
    private static ClientLevel world;
    private static int skipped;

    private Puffs() {
    }

    static void add(Puff p) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null || !wanted(mc)) return;
        if (level != world) {
            FIELD.clear();
            world = level;
        }
        //? if >=1.15 && <1.21.9 {
        Carrier.wake(level);
        //?}
        int light = Lens.light(level, new BlockPos((int) Math.floor(p.x), (int) Math.floor(p.y + 0.3), (int) Math.floor(p.z)));
        float block = (light >> 4 & 15) / 15f, sky = (light >> 20 & 15) / 15f;
        FIELD.add(p, 0.04f + 0.96f * Math.max(block / (4 - 3 * block), sky / (4 - 3 * sky) * Lens.sky(1)), light);
    }

    /** What the player has chosen for the particles. */
    private static boolean wanted(Minecraft mc) {
        //? if >=1.19 {
        ParticleStatus s = mc.options.particles().get();
        //?} else {
        /*ParticleStatus s = mc.options.particles;
        *///?}
        return s == ParticleStatus.ALL || s == ParticleStatus.DECREASED && (skipped++ & 1) == 0;
    }

    static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != world) {
            FIELD.clear();
            world = null;
        } else if (!mc.isPaused()) {
            FIELD.tick(0.05f);
        }
    }

    //? if >=1.15 {
    /** Null until its image arrives. The type of the shadows is the only one that neither hides what is behind nor cuts what is almost see-through; shader packs do not draw it. */
    private static RenderType type() {
        ResourceLocation image = SmoothTexture.over(IMAGE, false, 512);
        return image == null ? null : ShaderPacks.inUse() ? Types.clear(image) : /*? if >=1.17 {*/Types.shadow(image)/*?} else {*//*unlit(Types.shadow(image))*//*?}*/;
    }

    //? if <1.17 {
    /*// Until 1.16 that one turns on the lamps of the game, which would make the clouds almost half as bright again.
    private static RenderType unlit(RenderType usual) {
        return new RenderType("totelumregistries:puffs", usual.format(), usual.mode(), usual.bufferSize(), false, true, () -> {
            usual.setupRenderState();
            RenderSystem.disableLighting();
        }, usual::clearRenderState) {
        };
    }
    *///?}

    private static void put(VertexConsumer out, float partial) {
        if (bent.length < FIELD.room()) bent = new float[FIELD.room() * 3 / 2];
        float[] b = bent;
        Vec3 c = Lens.at();
        int n = FIELD.build(c.x, c.y, c.z, Lens.yaw(), Lens.pitch(), partial, !ShaderPacks.inUse(), b);
        for (int i = 0, end = n * PuffField.VERTEX; i < end; i += PuffField.VERTEX) {
            int argb = (int) (b[i + 8] * 255) << 24 | (int) (b[i + 5] * 255) << 16 | (int) (b[i + 6] * 255) << 8 | (int) (b[i + 7] * 255);
            Meshes.corner(out, b[i], b[i + 1], b[i + 2], argb, b[i + 3], b[i + 4], OverlayTexture.NO_OVERLAY, (int) b[i + 9], 0, 1, 0);
        }
    }

    //?} else {
    /*// When the game has finished the world, with its matrices: here the water goes after the particles.
    public static void draw(float partial) {
        if (FIELD.count() == 0) return;
        ResourceLocation image = SmoothTexture.over(IMAGE, false, 512);
        if (image == null) return;
        boolean lit = !ShaderPacks.inUse();
        if (bent.length < FIELD.room()) bent = new float[FIELD.room() * 3 / 2];
        float[] b = bent;
        Vec3 c = Lens.at();
        int n = FIELD.build(c.x, c.y, c.z, Lens.yaw(), Lens.pitch(), partial, lit, b);
        if (n == 0) return;
        Corners.begin();
        for (int i = 0, end = n * PuffField.VERTEX; i < end; i += PuffField.VERTEX) {
            int argb = (int) (b[i + 8] * 255) << 24 | (int) (b[i + 5] * 255) << 16 | (int) (b[i + 6] * 255) << 8 | (int) (b[i + 7] * 255);
            Corners.add(b[i], b[i + 1], b[i + 2], argb, b[i + 3], b[i + 4], (int) b[i + 9], 0, 1, 0);
        }
        // Their light is already in their color, unless a shader pack puts its own.
        boolean had = Corners.lights(!lit);
        // The game has just turned it off, but its numbers are still there.
        GlStateManager.enableFog();
        GlStateManager.disableLighting();
        GlStateManager.disableCull();
        GlStateManager.disableAlphaTest();
        GlStateManager.enableBlend();
        Corners.usualBlend();
        GlStateManager.depthMask(false);
        GlStateManager.shadeModel(GL11.GL_SMOOTH);
        Sheets.bind(image);
        Corners.draw(true, !lit);
        GlStateManager.shadeModel(GL11.GL_FLAT);
        GlStateManager.depthMask(true);
        GlStateManager.disableBlend();
        GlStateManager.enableAlphaTest();
        GlStateManager.enableCull();
        GlStateManager.disableFog();
        Corners.lights(had);
    }
    *///?}

    //? if >=1.15 && <26.2 {
    /** Right now. */
    private static void draw(float partial) {
        RenderType type = FIELD.count() == 0 ? null : type();
        if (type == null) return;
        MultiBufferSource.BufferSource all = Minecraft.getInstance().renderBuffers().bufferSource();
        put(all.getBuffer(type), partial);
        all.endBatch(type);
    }
    //?}

    //? if >=1.15 && <1.21.9 {
    /** A particle that draws them all. */
    private static final class Carrier extends Particle {
        private static Carrier now;

        private final ClientLevel home;
        private long ticked = System.nanoTime();
        private int idle;

        private Carrier(ClientLevel level, Vec3 at) {
            super(level, at.x, at.y, at.z);
            home = level;
            around(at);
        }

        static void wake(ClientLevel level) {
            // The game throws all its particles away without a word when the world or the resource packs change.
            if (now != null && now.home == level && now.isAlive() && System.nanoTime() - now.ticked < 1_000_000_000L) return;
            now = new Carrier(level, Lens.at());
            Minecraft.getInstance().particleEngine.add(now);
        }

        /** It is always in sight: each cloud looks after itself. */
        private void around(Vec3 at) {
            setBoundingBox(new AABB(at.x - 200, at.y - 200, at.z - 200, at.x + 200, at.y + 200, at.z + 200));
        }

        @Override
        public void tick() {
            ticked = System.nanoTime();
            around(Lens.at());
            idle = FIELD.count() > 0 ? 0 : idle + 1;
            if (this != now || idle > 200) remove();
        }

        //? if neoforge && >=1.21.4 {
        /*// NeoForge goes through the custom ones twice in a frame, and the first time is before the water: this kind goes only after it.
        private static final ParticleRenderType AFTER_WATER = new ParticleRenderType("totelumregistries:puffs", RenderType.translucentParticle(net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_PARTICLES));

        @Override
        public void render(VertexConsumer unused, Camera camera, float partial) {
            if (this == now) draw(partial);
        }
        *///?} elif >=1.21.4 {
        /*@Override
        public void render(VertexConsumer unused, Camera camera, float partial) {
        }

        @Override
        public void renderCustom(PoseStack pose, MultiBufferSource buffers, Camera camera, float partial) {
            if (this == now) draw(partial);
        }
        *///?} else {
        @Override
        public void render(VertexConsumer unused, Camera camera, float partial) {
            if (this != now) return;
            draw(partial);
            // As the particles that come after it expect it.
            Minecraft.getInstance().gameRenderer.lightTexture().turnOnLightLayer();
            RenderSystem.enableDepthTest();
        }
        //?}

        @Override
        public ParticleRenderType getRenderType() {
            //? if neoforge && >=1.21.4 {
            /*return AFTER_WATER;
            *///?} else {
            return ParticleRenderType.CUSTOM;
            //?}
        }
    }
    //?} elif >=1.21.9 {
    /*// From the engine of the particles, when it looks at the world.
    public static void extract(ParticlesRenderState to, float partial) {
        if (FIELD.count() > 0) to.add(new Group(partial));
    }

    private record Group(float partial) implements ParticleGroupRenderState {
        @Override
        public void submit(SubmitNodeCollector nodes, CameraRenderState camera) {
            //? if >=26.2 {
            /^RenderType type = type();
            if (type == null) return;
            PoseStack pose = new PoseStack();
            // What is see-through goes before the water, and there they would look as if they were under it.
            if (nodes.order(0) instanceof SubmitNodeCollection all) all.afterTerrain.submit(new CustomFeatureRenderer.Submit(pose.last(), type, (at, out) -> put(out, partial)));
            else nodes.submitCustomGeometry(pose, type, (at, out) -> put(out, partial));
            ^///?} elif >=26.1 {
            /^nodes.submitParticleGroup(new AfterWater(partial));
            ^///?} else {
            RenderType type = type();
            if (type != null) nodes.submitCustomGeometry(new PoseStack(), type, (at, out) -> put(out, partial));
            //?}
        }
    }

    //? if >=26.1 && <26.2 {
    /^// What is see-through goes before the water, and there they would look as if they were under it. The particles are asked twice.
    private record AfterWater(float partial) implements SubmitNodeCollector.ParticleGroupRenderer {
        @Override
        public boolean isEmpty() {
            return false;
        }

        @Override
        public QuadParticleRenderState.PreparedBuffers prepare(ParticleFeatureRenderer.ParticleBufferCache own, boolean seeThrough) {
            if (seeThrough) draw(partial);
            return null;
        }

        @Override
        public void render(QuadParticleRenderState.PreparedBuffers buffers, ParticleFeatureRenderer.ParticleBufferCache own, RenderPass pass, TextureManager textures) {
        }
    }
    ^///?}
    *///?}
}
