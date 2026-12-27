//? if >=26.2 {
/*package totelumarpinades.registries.impl.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.feature.FeatureFrameContext;
import net.minecraft.client.renderer.feature.FeatureRenderer;
import net.minecraft.client.renderer.feature.FeatureRendererMap;
import net.minecraft.client.renderer.feature.FeatureRendererType;
import net.minecraft.client.renderer.feature.submit.SubmitNode;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import totelumarpinades.registries.api.Totelum;
import totelumarpinades.registries.api.client.CreatureLook;
import totelumarpinades.registries.api.client.SkinnedMesh;
import totelumarpinades.registries.impl.Ids;
import totelumarpinades.registries.internal.MeshBytes;

import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.List;

//? if >=26.4 {
/^import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexFormat;
^///?} elif >=26.3 {
/^import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.vertex.VertexFormat;
^///?}
//? if >=26.3 {
/^import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.BindGroupLayout;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompiledRenderPipeline;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.IndexType;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.UniformType;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.minecraft.client.renderer.oit.OitStage;
^///?} else {
import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.IndexType;
import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.BindGroupLayout;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.rendertype.OutputTarget;

import java.util.Optional;
import java.util.OptionalDouble;
//?}
//? if <26.4 {
import com.mojang.blaze3d.systems.ScissorState;
//?}

// The same as SkinProgram, with what the game offers: from 26.2 on it may be drawing without OpenGL. The program is the same too.
public final class DeviceSkin implements FeatureRenderer<DeviceSkin.Node> {
    private static final FeatureRendererType<Node> TYPE = FeatureRendererType.create("Totelum creatures");

    // The meshes of a creature, with its place as Poses reads it.
    record Node(List<GpuSkin.Sheet> sheets, float[] place, int light, int overlay) implements SubmitNode {
        @Override
        public FeatureRendererType<Node> featureType() {
            return TYPE;
        }
    }

    private static final ResourceLocation NAME = Ids.of("totelumregistries:creature");
    private static final String[] BLOCKS = {"Projection", "Lighting", "Fog", "Body", "Hide"}, IMAGES = {"Skin", "Flash", "Lights", "Stain", "Relief"};
    // Numbers of four bytes of the two blocks that are ours. In a block, what has three numbers takes the place of four.
    private static final int BODY = 52, HIDE = 28;
    // As MeshBytes writes them.
    private static final VertexFormat CORNER = VertexFormat.builder(0)
            .addAttribute("Position", GpuFormat.RGB32_FLOAT)
            .addAttribute("Normal", GpuFormat.RGBA8_SNORM)
            .addAttribute("Uv", GpuFormat.RG16_UNORM)
            .addAttribute("Tint", GpuFormat.RGBA8_UNORM)
            .addAttribute("Bone", GpuFormat.RGBA8_UINT)
            .addAttribute("Weight", GpuFormat.RGBA8_UNORM)
            .addAttribute("Hair", GpuFormat.RGBA8_SNORM)
            .build();
    private static final RenderPipeline SKIN = pipeline("creature", true), EDGES = pipeline("creature_edges", false);

    private static boolean tried;
    private static boolean broken;

    // What has been got ready in this frame, by groups.
    private final List<List<Draw>> groups = new ArrayList<>();
    private final float[] view = new float[16];

    private record Image(GpuTextureView view, GpuSampler sampler) {
    }

    private record Draw(Kept mesh, GpuBufferSlice body, GpuBufferSlice hide, GpuBufferSlice edges, int times, Image skin, Image stain, Image relief) {
    }

    private static final class Kept extends Sent {
        private GpuBuffer points;
        private GpuBuffer corners;

        Kept(SkinnedMesh mesh) {
            super(mesh);
        }

        static Kept of(SkinnedMesh mesh) {
            return mesh.handle instanceof Kept k ? k : new Kept(mesh);
        }

        @Override
        protected void send(ByteBuffer p, ByteBuffer c) {
            points = RenderSystem.getDevice().createBuffer(() -> "Totelum mesh", GpuBuffer.USAGE_VERTEX, p);
            corners = RenderSystem.getDevice().createBuffer(() -> "Totelum mesh corners", GpuBuffer.USAGE_INDEX, c);
        }

        @Override
        protected void free() {
            points.close();
            corners.close();
        }
    }

    // The game has someone for each kind of thing that it draws: this is the one of the creatures.
    public static void join(FeatureRendererMap all) {
        all.put(TYPE, new DeviceSkin());
    }

    // hides: what is behind.
    private static RenderPipeline pipeline(String name, boolean hides) {
        BindGroupLayout.Builder in = BindGroupLayout.builder();
        for (String s : BLOCKS) in.withUniform(s, UniformType.UNIFORM_BUFFER);
        for (String s : IMAGES) {
            //? if >=26.3 {
            /^in.withUniform(s, UniformType.COMBINED_IMAGE_SAMPLER);
            ^///?} else {
            in.withSampler(s);
            //?}
        }
        DepthStencilState usual = DepthStencilState.DEFAULT;
        return RenderPipeline.builder().withLocation(Ids.of("totelumregistries:pipeline/" + name))
                .withVertexShader(NAME).withFragmentShader(NAME).withShaderDefine("BLOCKS").withShaderDefine("DEVICE")
                .withBindGroupLayout(in.build()).withVertexBinding(0, CORNER).withPrimitiveTopology(PrimitiveTopology.TRIANGLES).withCull(false)
                .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
                .withDepthStencilState(hides ? usual : new DepthStencilState(usual.depthTest(), false)).build();
    }

    static boolean works() {
        //? if <26.3 {
        if (!tried) {
            tried = true;
            if (!RenderSystem.getDevice().precompilePipeline(SKIN).isValid() || !RenderSystem.getDevice().precompilePipeline(EDGES).isValid()) fail();
        }
        //?}
        return !broken;
    }

    private static void fail() {
        if (!broken) LogManager.getLogger(Totelum.ID).warn("The creatures will be bent in the processor: this graphics card does not take the program");
        broken = true;
    }

    static boolean ready(SkinnedMesh mesh) {
        return Kept.of(mesh).ready(mesh);
    }

    // ------------------------------------------ before the game starts to draw

    @Override
    public void prepareGroup(FeatureFrameContext c, List<Node> nodes, boolean ordered) {
        Sent.tidy();
        Poses.read(RenderSystem.getModelViewMatrixCopy(), view, 0);
        List<Draw> all = new ArrayList<>();
        for (Node n : nodes) {
            // Most meshes of a creature share the bones.
            float[] bones = null;
            GpuBufferSlice body = null;
            for (GpuSkin.Sheet s : n.sheets) {
                Kept k = Kept.of(s.mesh());
                k.now(s.mesh());
                if (s.matrices() != bones) body = body(n, bones = s.matrices());
                CreatureLook l = s.look();
                Image skin = image(s.texture());
                boolean stained = !s.loose() && l.stain != null && l.stained > 0.004f, raised = !s.loose() && l.relief != null && l.reliefShown > 0.004f;
                Image stain = stained ? image(SmoothTexture.over(l.stain, false, s.side())) : null, relief = raised ? image(SmoothTexture.over(l.relief, true, s.side())) : null;
                int layers = s.loose() ? 0 : s.layers();
                all.add(new Draw(k, body, hide(l, layers, stain != null, relief != null, s.loose() ? SkinProgram.LOCKS : SkinProgram.SKIN),
                        s.loose() ? hide(l, 0, false, false, SkinProgram.LOCK_EDGES) : null, 1 + layers, skin, stain == null ? skin : stain, relief == null ? skin : relief));
            }
        }
        groups.add(all);
    }

    // Null if it is not there yet.
    private static Image image(ResourceLocation t) {
        if (t == null) return null;
        TextureManager all = Minecraft.getInstance().getTextureManager();
        //? if >=26.4 {
        /^return new Image(all.getTexture(t).textureView(), all.getTexture(t).sampler());
        ^///?} else {
        return new Image(all.getTexture(t).getTextureView(), all.getTexture(t).getSampler());
        //?}
    }

    private GpuBufferSlice body(Node n, float[] matrices) {
        // The program expects room for as many bones as it takes, though there are less.
        int most = MeshBytes.MOST_BONES * SkinnedMesh.MATRIX;
        try (GpuBufferSlice.MappedView m = room(BODY + most)) {
            FloatBuffer to = m.data().asFloatBuffer();
            to.put(view).put(n.place, 0, 16);
            for (int i = 0; i < 3; i++) to.put(n.place, 16 + i * 3, 3).put(0);
            to.put(1).put(1).put(1).put(1);
            to.put(Float.intBitsToFloat(n.overlay & 0xFFFF)).put(Float.intBitsToFloat(n.overlay >> 16 & 0xFFFF));
            to.put(Float.intBitsToFloat((n.light & 0xFFFF) / 16)).put(Float.intBitsToFloat((n.light >> 16 & 0xFFFF) / 16));
            to.put(matrices, 0, Math.min(matrices.length, most));
            return m.slice();
        }
    }

    private static GpuBufferSlice hide(CreatureLook l, int layers, boolean stained, boolean raised, int kind) {
        try (GpuBufferSlice.MappedView m = room(HIDE)) {
            FloatBuffer to = m.data().asFloatBuffer();
            to.put(l.wet).put(l.eyeShine).put(stained ? Math.min(1, l.stained) : 0).put(kind);
            to.put((l.dirtColor >> 16 & 255) / 255f).put((l.dirtColor >> 8 & 255) / 255f).put((l.dirtColor & 255) / 255f).put(Math.max(0, Math.min(1, l.dirt)));
            to.put(l.fur).put(l.lean).put(Math.max(1, layers)).put(layers);
            to.put(l.swayX).put(l.swayY).put(l.swayZ).put(raised ? Math.min(1, l.reliefShown) : 0);
            to.put(l.red).put(l.green).put(l.blue).put(0);
            to.put(l.dirtX).put(l.dirtY).put(l.dirtZ).put(0);
            to.put(l.mud).put(1 / Math.max(0.01f, l.dirtPatch)).put(Math.max(0, Math.min(1, l.dried))).put(0);
            return m.slice();
        }
    }

    // In the graphics card, only for this frame.
    private static GpuBufferSlice.MappedView room(int numbers) {
        int apart = RenderSystem.getDevice().getDeviceInfo().limits().minUniformOffsetAlignment();
        return RenderSystem.getDevice().createCommandEncoder().transientMemory().allocateGpuMapped(numbers * 4L, apart, GpuBuffer.USAGE_UNIFORM);
    }

    // --------------------------------------------------------- when it draws

    //? if >=26.3 {
    /^@Override
    public void executeGroup(FeatureFrameContext c, OitStage stage, RenderPass pass, int group, List<Node> nodes, boolean ordered) {
        if (stage == null) draw(pass, groups.get(group));
    }
    ^///?} else {
    @Override
    public void executeGroup(FeatureFrameContext c, int group, List<Node> nodes, boolean ordered) {
        RenderTarget to = OutputTarget.MAIN_TARGET.getRenderTarget();
        GpuTextureView color = RenderSystem.outputColorTextureOverride, depth = RenderSystem.outputDepthTextureOverride;
        try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "Totelum creatures", color != null ? color : to.getColorTextureView(), Optional.empty(), depth != null ? depth : to.getDepthTextureView(), OptionalDouble.empty())) {
            draw(pass, groups.get(group));
        }
    }
    //?}

    private static void draw(RenderPass pass, List<Draw> all) {
        //? if >=26.3 {
        /^// Until it is known that it works, the first one is not seen.
        CompiledRenderPipeline skin = compiled(pass, SKIN), edges = compiled(pass, EDGES);
        if (skin == null || edges == null) {
            fail();
            return;
        }
        ^///?} else {
        RenderPipeline skin = SKIN, edges = EDGES;
        //?}
        //? if <26.4 {
        ScissorState cut = RenderSystem.getScissorStateForRenderTypeDraws();
        if (cut.enabled()) pass.enableScissor(cut.x(), cut.y(), cut.width(), cut.height());
        //?}
        GpuSampler plain = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
        Image flash = new Image(Minecraft.getInstance().gameRenderer.overlayTexture().getTextureView(), plain), lights = new Image(Minecraft.getInstance().gameRenderer.lightmap(), plain);
        for (Draw d : all) {
            pass.setPipeline(skin);
            RenderSystem.bindDefaultUniforms(pass);
            pass.setUniform("Body", d.body);
            pass.setUniform("Hide", d.hide);
            put(pass, "Skin", d.skin);
            put(pass, "Flash", flash);
            put(pass, "Lights", lights);
            put(pass, "Stain", d.stain);
            put(pass, "Relief", d.relief);
            pass.setVertexBuffer(0, d.mesh.points.slice());
            pass.setIndexBuffer(d.mesh.corners, d.mesh.small ? IndexType.SHORT : IndexType.INT);
            pass.drawIndexed(d.mesh.count, d.times, 0, 0, 0);
            if (d.edges == null) continue;
            // Their soft edges, without hiding what is behind.
            pass.setPipeline(edges);
            pass.setUniform("Hide", d.edges);
            pass.drawIndexed(d.mesh.count, 1, 0, 0, 0);
        }
        //? if <26.4 {
        if (cut.enabled()) pass.disableScissor();
        //?}
    }

    //? if >=26.3 {
    /^private static CompiledRenderPipeline compiled(RenderPass pass, RenderPipeline p) {
        //? if >=26.4 {
        /^¹return RenderSystem.getCompiledPipelineNullable(p, pass.activeSubpass());
        ¹^///?} else {
        return RenderSystem.getCompiledPipelineNullable(p);
        //?}
    }
    ^///?}

    private static void put(RenderPass pass, String name, Image i) {
        //? if >=26.3 {
        /^pass.setUniform(name, i.view, i.sampler);
        ^///?} else {
        pass.bindTexture(name, i.view, i.sampler);
        //?}
    }

    @Override
    public void finishExecute(FeatureFrameContext c) {
        groups.clear();
    }
}
*///?}
