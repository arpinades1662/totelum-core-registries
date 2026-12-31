//? if >=1.15 {
package totelumarpinades.registries.impl.client;

import net.minecraft.resources.ResourceLocation;

//? if >=1.21.11 {
/*import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
*///?} else {
import net.minecraft.client.renderer.RenderType;
//?}

/** Ways of drawing that the game has for a texture. */
final class Types {
    private Types() {
    }

    /** Solid, with the holes of the image. Up to 26.1, only the side that faces the camera. */
    static RenderType solid(ResourceLocation t) {
        //? if >=1.21.11 {
        /*return RenderTypes.entityCutout(t);
        *///?} else {
        return RenderType.entityCutout(t);
        //?}
    }

    /** The same, on both sides. */
    static RenderType both(ResourceLocation t) {
        //? if >=26.1 {
        /*return RenderTypes.entityCutout(t);
        *///?} elif >=1.21.11 {
        /*return RenderTypes.entityCutoutNoCull(t);
        *///?} else {
        return RenderType.entityCutoutNoCull(t);
        //?}
    }

    /** See-through. */
    static RenderType clear(ResourceLocation t) {
        //? if >=1.21.11 {
        /*return RenderTypes.entityTranslucent(t);
        *///?} else {
        return RenderType.entityTranslucent(t);
        //?}
    }

    /** See-through, and it neither hides what is behind nor cuts what is almost invisible. Shader packs do not draw it. */
    static RenderType shadow(ResourceLocation t) {
        //? if >=1.21.11 {
        /*return RenderTypes.entityShadow(t);
        *///?} elif <1.16 {
        /*// The game had not made its own yet: this one does not hide either, but it cuts what cannot be seen.
        return RenderType.entityNoOutline(t);
        *///?} else {
        return RenderType.entityShadow(t);
        //?}
    }

    /** See-through, with its own light and only from the front. */
    static RenderType glow(ResourceLocation t) {
        //? if >=1.21.11 {
        /*return RenderTypes.text(t);
        *///?} else {
        return RenderType.text(t);
        //?}
    }

    //? if >=26.3 {
    /*// Only the shine of the enchantments, over what is already drawn. The game only keeps it apart for its shields.
    static RenderType shine() {
        return RenderTypes.patternedShieldGlint();
    }
    *///?} elif >=1.21.11 {
    /*// Only the shine of the enchantments, over what is already drawn.
    static RenderType shine() {
        return RenderTypes.entityGlint();
    }
    *///?} elif >=1.21.9 {
    /*// Only the shine of the enchantments, over what is already drawn.
    static RenderType shine() {
        return RenderType.entityGlint();
    }
    *///?}

    /** What the outline of the glowing creatures is made from. */
    static RenderType outline(ResourceLocation t) {
        //? if >=1.21.11 {
        /*return RenderTypes.outline(t);
        *///?} else {
        return RenderType.outline(t);
        //?}
    }
}
//?}
