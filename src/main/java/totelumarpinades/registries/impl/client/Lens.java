package totelumarpinades.registries.impl.client;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

//? if >=26.2 {
/*import net.minecraft.util.LightCoordsUtil;
*///?} elif >=1.15 {
import net.minecraft.client.renderer.LevelRenderer;
//?}
//? if >=1.21.11 {
/*import net.minecraft.world.attribute.EnvironmentAttributes;
*///?}
//? if >=1.20 && <1.21.5 {
import com.mojang.blaze3d.systems.RenderSystem;
//?}

/** Where the player looks from, and with what light: hardly any of it has the same name in two versions. */
final class Lens {
    /** With the options that the game comes with. */
    static final float USUAL_ZOOM = 1.43f;

    private Lens() {
    }

    private static Camera camera() {
        //? if >=26.2 {
        /*return Minecraft.getInstance().gameRenderer.mainCamera();
        *///?} else {
        return Minecraft.getInstance().gameRenderer.getMainCamera();
        //?}
    }

    static Vec3 at() {
        //? if >=1.21.11 {
        /*return camera().position();
        *///?} else {
        return camera().getPosition();
        //?}
    }

    static float yaw() {
        //? if >=1.21.11 {
        /*return camera().yRot();
        *///?} else {
        return camera().getYRot();
        //?}
    }

    static float pitch() {
        //? if >=1.21.11 {
        /*return camera().xRot();
        *///?} else {
        return camera().getXRot();
        //?}
    }

    /** 1 is a right angle from the bottom to the top of the screen, and more is closer. */
    static float zoom() {
        //? if >=1.20 && <1.21.5 {
        float z = RenderSystem.getProjectionMatrix().m11();
        // The menus have no perspective.
        return z > 0 ? z : USUAL_ZOOM;
        //?} else {
        /*Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return USUAL_ZOOM;
        //? if >=1.21.2 {
        /^float by = mc.player.getFieldOfViewModifier(mc.options.getCameraType().isFirstPerson(), mc.options.fovEffectScale().get().floatValue());
        ^///?} else {
        float by = mc.player.getFieldOfViewModifier();
        //?}
        //? if >=1.19 {
        /^double wide = mc.options.fov().get() * by;
        ^///?} else {
        double wide = mc.options.fov * by;
        //?}
        return (float) (1 / Math.tan(Math.toRadians(Math.max(1, Math.min(170, wide))) / 2));
        *///?}
    }

    /** How much of the light of the sky is left: 1 by day, and 0.2 at night. */
    static float sky(float partial) {
        if (Minecraft.getInstance().level == null) return 1;
        //? if >=1.21.11 {
        /*// It has gone from 0.24.
        return (camera().attributeProbe().getValue(EnvironmentAttributes.SKY_LIGHT_FACTOR, partial) - 0.24f) / 0.76f * 0.8f + 0.2f;
        *///?} else {
        return Minecraft.getInstance().level.getSkyDarken(partial);
        //?}
    }

    /** From 0, pitch dark, to 1. @param light both of a place, as the game packs them */
    static float bright(int light, float partial) {
        float day = (sky(partial) - 0.2f) / 0.8f;
        return Math.max((light >> 4 & 15) / 15f, (light >> 20 & 15) / 15f * Math.max(0, Math.min(1, day)));
    }

    /** That of the blocks and that of the sky, as the game packs them. */
    static int light(ClientLevel level, BlockPos at) {
        //? if >=26.2 {
        /*return LightCoordsUtil.getLightCoords(level, at);
        *///?} elif >=26.1 {
        /*return LevelRenderer.getLightCoords(level, at);
        *///?} elif <1.15 {
        /*return level.getLightColor(at, 0);
        *///?} else {
        return LevelRenderer.getLightColor(level, at);
        //?}
    }
}
