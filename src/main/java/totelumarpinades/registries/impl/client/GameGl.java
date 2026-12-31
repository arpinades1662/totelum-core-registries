//? if >=1.15 && <26.2 {
package totelumarpinades.registries.impl.client;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;

//? if >=1.21.5 {
/*import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.opengl.GlTexture;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.textures.GpuTexture;
import org.lwjgl.opengl.GL11;

import java.util.OptionalDouble;
import java.util.OptionalInt;
*///?} else {
import net.minecraft.client.renderer.RenderType;
//?}
//? if >=1.21.5 && <1.21.11 {
/*import net.minecraft.client.renderer.RenderType;
*///?}
//? if >=1.21.6 {
/*import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.textures.GpuTextureView;
import totelumarpinades.registries.mixin.GlBufferMixin;
*///?}
//? if >=1.21.11 {
/*import net.minecraft.client.renderer.GameRenderer;
import org.lwjgl.opengl.GL33;
*///?}
//? if >=1.17 {
import com.mojang.blaze3d.systems.RenderSystem;
//?} else {
/*import com.mojang.blaze3d.systems.RenderSystem;
import org.lwjgl.opengl.GL11;
*///?}
//? if >=1.17 && <1.21.5 {
import com.mojang.blaze3d.vertex.BufferUploader;
import java.nio.FloatBuffer;
//?}
//? if >=1.21.2 && <1.21.6 {
/*import net.minecraft.client.renderer.FogParameters;
*///?}
//? if >=1.21.5 && <1.21.6 {
/*import org.joml.Vector3f;
*///?}

/** Up to 26.1 the game only draws with OpenGL: how to get it ready for {@link SkinProgram}, and how to leave it as it was. */
final class GameGl {
    /** The game keeps the projection, the lamps and the fog in the graphics card. */
    //? if >=1.21.6 {
    /*static final boolean BLOCKS = true;
    *///?} else {
    static final boolean BLOCKS = false;
    //?}

    private static final float[] SOME = new float[16];
    //? if >=1.21.5 {
    /*// Nothing of the game draws while one of these is open.
    private static RenderPass pass;
    private static int program;
    *///?} else {
    private static RenderType open;
    //?}

    private GameGl() {
    }

    /** As for a solid mesh of the game seen from both sides, with this image, the red flash and the lights in the first places. */
    static void open(ResourceLocation skin) {
        //? if >=1.21.5 {
        /*RenderTarget to = Minecraft.getInstance().getMainRenderTarget();
        //? if >=1.21.6 {
        /^GpuTextureView color = RenderSystem.outputColorTextureOverride, depth = RenderSystem.outputDepthTextureOverride;
        pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "Totelum creature", color != null ? color : to.getColorTextureView(), OptionalInt.empty(), depth != null ? depth : to.getDepthTextureView(), OptionalDouble.empty());
        ^///?} else {
        pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(to.getColorTexture(), OptionalInt.empty(), to.getDepthTexture(), OptionalDouble.empty());
        //?}
        // The game remembers which one it was using. The rest it sets again when it starts another pass.
        program = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
        GlStateManager._disableScissorTest();
        GlStateManager._enableDepthTest();
        GlStateManager._depthFunc(GL11.GL_LEQUAL);
        GlStateManager._depthMask(true);
        GlStateManager._disableCull();
        GlStateManager._disablePolygonOffset();
        GlStateManager._enableBlend();
        GlStateManager._blendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ONE_MINUS_SRC_ALPHA);
        //? if >=26.1 {
        /^GlStateManager._colorMask(15);
        ^///?} else {
        GlStateManager._colorMask(true, true, true, true);
        //?}
        bind(0, number(skin));
        //? if >=1.21.11 {
        /^GameRenderer all = Minecraft.getInstance().gameRenderer;
        image(1, all.overlayTexture().getTextureView().texture());
        //? if >=26.1 {
        /^¹image(2, all.lightmap().texture());
        ¹^///?} else {
        image(2, all.lightTexture().getTextureView().texture());
        //?}
        ^///?} else {
        RenderType like = RenderType.entityCutoutNoCull(skin);
        like.setupRenderState();
        for (int i = 1; i < 3; i++) {
            //? if >=1.21.6 {
            /^image(i, RenderSystem.getShaderTexture(i).texture());
            ^///?} else {
            image(i, RenderSystem.getShaderTexture(i));
            //?}
        }
        like.clearRenderState();
        //?}
        *///?} else {
        open = RenderType.entityCutoutNoCull(skin);
        open.setupRenderState();
        //? if >=1.19 {
        BufferUploader.invalidate();
        //?} elif >=1.17 {
        /*BufferUploader.reset();
        *///?}
        // Before 1.17 they are already in their places.
        //? if >=1.17 {
        for (int i = 0; i < 3; i++) bind(i, RenderSystem.getShaderTexture(i));
        //?}
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        //?}
    }

    /** @param images how many places have had one */
    static void close(int images) {
        //? if >=1.21.5 {
        /*for (int i = images - 1; i >= 0; i--) bind(i, 0);
        GL30.glBindVertexArray(0);
        GL20.glUseProgram(program);
        pass.close();
        pass = null;
        *///?} else {
        RenderSystem.disableBlend();
        for (int i = images - 1; i >= 0; i--) bind(i, 0);
        GL30.glBindVertexArray(0);
        GL20.glUseProgram(0);
        open.clearRenderState();
        open = null;
        //?}
    }

    /** Whether what is drawn hides what is behind. */
    static void hides(boolean yes) {
        //? if >=1.21.5 {
        /*GlStateManager._depthMask(yes);
        *///?} else {
        RenderSystem.depthMask(yes);
        //?}
    }

    /** 0 if it is not there yet. */
    static int number(ResourceLocation texture) {
        if (texture == null) return 0;
        //? if >=1.21.5 {
        /*return real(Minecraft.getInstance().getTextureManager().getTexture(texture).getTexture()).glId();
        *///?} else {
        return Minecraft.getInstance().getTextureManager().getTexture(texture).getId();
        //?}
    }

    static void bind(int unit, int texture) {
        //? if >=1.21.5 {
        /*GlStateManager._activeTexture(0x84C0 + unit);
        GlStateManager._bindTexture(texture);
        //? if >=1.21.11 {
        /^// Each image knows how it is filtered. The game sets its own way again whenever it draws.
        GL33.glBindSampler(unit, 0);
        ^///?}
        *///?} else {
        RenderSystem.activeTexture(0x84C0 + unit);
        RenderSystem.bindTexture(texture);
        //?}
    }

    //? if >=1.21.5 {
    /*private static GlTexture real(GpuTexture of) {
        //? if neoforge && >=1.21.7 && <26.1 {
        /^// NeoForge can wrap them to check how they are used: always while developing, and for whoever turns it on.
        if (of instanceof net.neoforged.neoforge.client.blaze3d.validation.ValidationGpuTexture watched) of = watched.getRealTexture();
        ^///?}
        return (GlTexture) of;
    }

    private static void image(int unit, GpuTexture of) {
        GlTexture t = real(of);
        bind(unit, t.glId());
        //? if >=1.21.6 && <1.21.11 {
        /^t.flushModeChanges(GL11.GL_TEXTURE_2D);
        ^///?} elif <1.21.6 {
        t.flushModeChanges();
        //?}
    }
    *///?}

    //? if >=1.21.6 {
    /*private static void block(int which, GpuBufferSlice of) {
        if (of != null) SkinProgram.block(which, ((GlBufferMixin) of.buffer()).totelumregistries$number(), of.offset(), of.length());
    }
    *///?}

    /**
     * What the game would tell its own program.
     *
     * @param axes as {@link SkinProgram#place} wants them, with the place of the creature already there
     */
    static void tell(SkinProgram to, float[] axes, int light, int overlay) {
        // From 1.20.5 on, the meshes are drawn in the directions of the world. Before 1.18.1 the fog does not need them.
        //? if >=1.20.5 || <1.18.1 {
        /*for (int i = 0; i < 9; i++) axes[57 + i] = i % 4 == 0 ? 1 : 0;
        *///?} elif >=1.19.3 {
        RenderSystem.getInverseViewRotationMatrix().get(axes, 57);
        //?} else {
        /*RenderSystem.getInverseViewRotationMatrix().store(FloatBuffer.wrap(SOME));
        System.arraycopy(SOME, 0, axes, 57, 9);
        *///?}
        //? if >=1.21.6 {
        /*Poses.read(RenderSystem.getModelViewMatrix(), axes, 16);
        to.place(axes);
        to.lights(light, overlay, 1, 1, 1, 1);
        block(0, RenderSystem.getProjectionMatrixBuffer());
        block(1, RenderSystem.getShaderLights());
        block(2, RenderSystem.getShaderFog());
        *///?} elif >=1.17 {
        Poses.read(RenderSystem.getProjectionMatrix(), axes, 0);
        Poses.read(RenderSystem.getModelViewMatrix(), axes, 16);
        to.place(axes);
        float[] color = RenderSystem.getShaderColor();
        to.lights(light, overlay, color[0], color[1], color[2], color[3]);
        //? if >=1.21.2 {
        /*FogParameters f = RenderSystem.getShaderFog();
        to.fog(f.red(), f.green(), f.blue(), f.alpha(), f.start(), f.end(), f.shape().getIndex());
        *///?} else {
        float[] f = RenderSystem.getShaderFogColor();
        //? if >=1.18.2 {
        int shape = RenderSystem.getShaderFogShape().getIndex();
        //?} elif >=1.18.1 {
        /*// Always a cylinder.
        int shape = 1;
        *///?} else {
        /*int shape = 0;
        *///?}
        to.fog(f[0], f[1], f[2], f[3], RenderSystem.getShaderFogStart(), RenderSystem.getShaderFogEnd(), shape);
        //?}
        //? if >=1.21.5 {
        /*Vector3f[] lamps = RenderSystem.getShaderLights();
        to.lamps(lamps[0].x, lamps[0].y, lamps[0].z, lamps[1].x, lamps[1].y, lamps[1].z);
        *///?} else {
        // The game only gives the directions of the light to its own programs.
        var own = RenderSystem.getShader();
        if (own != null && own.LIGHT0_DIRECTION != null && own.LIGHT1_DIRECTION != null) {
            RenderSystem.setupShaderLights(own);
            FloatBuffer a = own.LIGHT0_DIRECTION.getFloatBuffer(), b = own.LIGHT1_DIRECTION.getFloatBuffer();
            to.lamps(a.get(0), a.get(1), a.get(2), b.get(0), b.get(1), b.get(2));
        } else {
            to.lamps(0.16f, 0.81f, -0.57f, -0.16f, 0.81f, 0.57f);
        }
        //?}
        //?} else {
        /*// Everything is where OpenGL had it before there were programs.
        GL11.glGetFloatv(GL11.GL_PROJECTION_MATRIX, SOME);
        System.arraycopy(SOME, 0, axes, 0, 16);
        GL11.glGetFloatv(GL11.GL_MODELVIEW_MATRIX, SOME);
        System.arraycopy(SOME, 0, axes, 16, 16);
        to.place(axes);
        to.lights(light, overlay, 1, 1, 1, 1);
        GL11.glGetLightfv(GL11.GL_LIGHT0, GL11.GL_POSITION, SOME);
        float x = SOME[0], y = SOME[1], z = SOME[2];
        GL11.glGetLightfv(GL11.GL_LIGHT1, GL11.GL_POSITION, SOME);
        to.lamps(x, y, z, SOME[0], SOME[1], SOME[2]);
        GL11.glGetFloatv(GL11.GL_FOG_COLOR, SOME);
        float some = GL11.glIsEnabled(GL11.GL_FOG) ? SOME[3] : 0;
        // Under water it is thicker and thicker, without an end.
        if (GL11.glGetInteger(GL11.GL_FOG_MODE) == GL11.GL_LINEAR) to.fog(SOME[0], SOME[1], SOME[2], some, GL11.glGetFloat(GL11.GL_FOG_START), GL11.glGetFloat(GL11.GL_FOG_END), 2);
        else to.fog(SOME[0], SOME[1], SOME[2], some, GL11.glGetFloat(GL11.GL_FOG_DENSITY), 0, 3);
        *///?}
    }
}
//?} elif <1.15 {
/*package totelumarpinades.registries.impl.client;

import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureObject;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;

import java.nio.ByteBuffer;

// The game draws without programs: everything that SkinProgram needs to know is asked to OpenGL, and all it touches goes back as it was.
final class GameGl {
    static final boolean BLOCKS = false;

    private static final float[] SOME = new float[16];
    // What there was in the places of its images, or -1 where nothing has been put yet.
    private static final int[] BEFORE = {-1, -1, -1, -1, -1};
    private static int flash;
    private static int program;
    private static int array;
    private static boolean lit;

    private GameGl() {
    }

    // The skin, the red flash and the lights in the first places. The game has the lights in the second one.
    static void open(ResourceLocation skin) {
        program = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
        array = GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING);
        lit = Corners.lights();
        // It chooses by itself what is not seen.
        GlStateManager.disableAlphaTest();
        GlStateManager.enableBlend();
        Corners.usualBlend();
        if (flash == 0) flash = points();
        bind(0, number(skin));
        bind(1, flash);
        // Where the game does not use its image of the lights, everything has all of it.
        bind(2, lit ? BEFORE[1] : flash);
    }

    static void close(int images) {
        GL20.glUseProgram(program);
        GL30.glBindVertexArray(array);
        for (int i = BEFORE.length - 1; i >= 0; i--) {
            if (BEFORE[i] < 0) continue;
            bind(i, BEFORE[i]);
            BEFORE[i] = -1;
        }
        GlStateManager.disableBlend();
        GlStateManager.enableAlphaTest();
        // What has come from an array leaves the current color of OpenGL in the air.
        Corners.white();
    }

    // Whether what is drawn hides what is behind.
    static void hides(boolean yes) {
        GlStateManager.depthMask(yes);
    }

    // 0 if it is not there yet.
    static int number(ResourceLocation texture) {
        if (texture == null) return 0;
        TextureManager all = Minecraft.getInstance().getTextureManager();
        TextureObject t = all.getTexture(texture);
        if (t == null) {
            all.bind(texture);
            t = all.getTexture(texture);
        }
        return t.getId();
    }

    // Not through the game, that believes to know what there is in each place: at the end it is right again.
    static void bind(int unit, int texture) {
        GlStateManager.activeTexture(GLX.GL_TEXTURE0 + unit);
        if (BEFORE[unit] < 0) BEFORE[unit] = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, texture);
        GlStateManager.activeTexture(GLX.GL_TEXTURE0);
    }

    // Two points: white, that changes nothing, and the red of the blows, that covers as much as in the rest of the game.
    private static int points() {
        int t = GL11.glGenTextures(), before = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, t);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL12.GL_TEXTURE_MAX_LEVEL, 0);
        ByteBuffer b = BufferUtils.createByteBuffer(8);
        b.put((byte) 255).put((byte) 255).put((byte) 255).put((byte) 255).put((byte) 255).put((byte) 0).put((byte) 0).put((byte) 179);
        b.position(0);
        // How the last image of the game was told to be read.
        int[] kinds = {GL11.GL_UNPACK_ROW_LENGTH, GL11.GL_UNPACK_SKIP_ROWS, GL11.GL_UNPACK_SKIP_PIXELS}, was = new int[kinds.length];
        for (int i = 0; i < kinds.length; i++) {
            was[i] = GL11.glGetInteger(kinds[i]);
            GL11.glPixelStorei(kinds[i], 0);
        }
        GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA8, 2, 1, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, b);
        for (int i = 0; i < kinds.length; i++) GL11.glPixelStorei(kinds[i], was[i]);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, before);
        return t;
    }

    // What the game has told OpenGL for its own way of drawing. The overlay is 1 with the red of the blows.
    static void tell(SkinProgram to, float[] axes, int light, int overlay) {
        for (int i = 0; i < 9; i++) axes[57 + i] = i % 4 == 0 ? 1 : 0;
        GL11.glGetFloatv(GL11.GL_PROJECTION_MATRIX, SOME);
        System.arraycopy(SOME, 0, axes, 0, 16);
        GL11.glGetFloatv(GL11.GL_MODELVIEW_MATRIX, SOME);
        System.arraycopy(SOME, 0, axes, 16, 16);
        to.place(axes);
        to.lights(lit ? light : 0, overlay, 1, 1, 1, 1);
        GL11.glGetLightfv(GL11.GL_LIGHT0, GL11.GL_POSITION, SOME);
        float x = SOME[0], y = SOME[1], z = SOME[2];
        GL11.glGetLightfv(GL11.GL_LIGHT1, GL11.GL_POSITION, SOME);
        to.lamps(x, y, z, SOME[0], SOME[1], SOME[2]);
        GL11.glGetFloatv(GL11.GL_FOG_COLOR, SOME);
        float some = GL11.glIsEnabled(GL11.GL_FOG) ? 1 : 0;
        // In water it is thicker and thicker, without an end.
        if (GL11.glGetInteger(GL11.GL_FOG_MODE) == GL11.GL_LINEAR) to.fog(SOME[0], SOME[1], SOME[2], some, GL11.glGetFloat(GL11.GL_FOG_START), GL11.glGetFloat(GL11.GL_FOG_END), 2);
        else to.fog(SOME[0], SOME[1], SOME[2], some, GL11.glGetFloat(GL11.GL_FOG_DENSITY), 0, 3);
    }
}
*///?}
