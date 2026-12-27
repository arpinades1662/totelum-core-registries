package totelumarpinades.registries.impl.client;

import net.minecraft.resources.ResourceLocation;
import totelumarpinades.registries.api.client.CreatureLook;
import totelumarpinades.registries.api.client.SkinnedMesh;

//? if <26.2 {
import org.apache.logging.log4j.LogManager;
import totelumarpinades.registries.api.Totelum;
import totelumarpinades.registries.internal.MeshBytes;

import java.io.IOException;
//?}

/**
 * Bends the meshes in the graphics card, with fur: they are sent once, and then each frame only sends the bones.
 * Shader packs replace the programs of the game, so with them the meshes are bent in the processor.
 */
final class GpuSkin {
    //? if >=1.21.9 {
    /*// A mesh that waits to be drawn, with its own copy of what it needs.
    record Sheet(SkinnedMesh mesh, ResourceLocation texture, float[] matrices, CreatureLook look, int layers, boolean loose, int side) {
    }
    *///?}

    private GpuSkin() {
    }

    //? if <26.2 {
    private static final float[] AXES = new float[66];
    private static SkinProgram program;
    private static boolean tried;
    /** The game is ready for the meshes of one creature: it is done once, and {@link #close} undoes it. */
    private static boolean open;
    private static int skin;
    private static int images;
    /** The bones that the program has now. Most meshes of a creature share them, but not all. */
    private static float[] bones;

    static boolean works() {
        if (!tried) {
            tried = true;
            try {
                program = new SkinProgram(GameGl.BLOCKS);
            } catch (IOException | RuntimeException e) {
                LogManager.getLogger(Totelum.ID).warn("The creatures will be bent in the processor: this graphics card does not take the program", e);
            }
        }
        return program != null;
    }

    static boolean ready(SkinnedMesh mesh) {
        return SkinProgram.ready(mesh);
    }

    /**
     * After the last mesh of the creature, and before anything else draws, {@link #close} has to be called.
     *
     * @param fresh  the first mesh of this creature in this frame: what is common to all of them is sent again
     * @param layers of fur over the skin
     * @param loose  strips with see-through edges
     * @param side   pixels that its images need to look sharp
     * @param place  of the creature, as {@link Poses} reads it
     */
    static void draw(SkinnedMesh mesh, ResourceLocation texture, float[] matrices, CreatureLook look, boolean fresh, int layers, boolean loose, int side, float[] place, int light, int overlay) {
        int stain = !loose && look.stain != null && look.stained > 0.004f ? GameGl.number(SmoothTexture.over(look.stain, false, side)) : 0;
        int relief = !loose && look.relief != null && look.reliefShown > 0.004f ? GameGl.number(SmoothTexture.over(look.relief, true, side)) : 0;
        if (!open) {
            open = true;
            GameGl.open(texture);
            program.use();
            skin = GameGl.number(texture);
            images = 3;
        } else if (GameGl.number(texture) != skin) {
            GameGl.bind(0, skin = GameGl.number(texture));
        }
        if (stain != 0) GameGl.bind(3, stain);
        if (relief != 0) GameGl.bind(4, relief);
        images = Math.max(images, relief != 0 ? 5 : stain != 0 ? 4 : 0);
        if (fresh) {
            System.arraycopy(place, 0, AXES, 32, place.length);
            GameGl.tell(program, AXES, light, overlay);
        }
        // All of them: the next mesh may share them and have more.
        if (fresh || matrices != bones) program.bones(bones = matrices, Math.min(matrices.length / SkinnedMesh.MATRIX, MeshBytes.MOST_BONES));
        program.draw(mesh, look, loose ? 0 : layers, stain != 0, relief != 0, loose ? SkinProgram.LOCKS : SkinProgram.SKIN);
        if (loose) {
            // Their soft edges, without hiding what is behind.
            GameGl.hides(false);
            program.draw(mesh, look, 0, false, false, SkinProgram.LOCK_EDGES);
            GameGl.hides(true);
        }
    }

    /** Leaves everything as the game expects it. */
    static void close() {
        if (!open) return;
        GameGl.close(images);
        open = false;
        bones = null;
    }
    //?} else {
    /*static boolean works() {
        return DeviceSkin.works();
    }

    static boolean ready(SkinnedMesh mesh) {
        return DeviceSkin.ready(mesh);
    }
    *///?}
}
