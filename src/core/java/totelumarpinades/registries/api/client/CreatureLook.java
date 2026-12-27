package totelumarpinades.registries.api.client;

/**
 * Details of the surface of a creature. Set them before drawing its meshes; they start clean for each creature.
 *
 * <p>The fur needs {@link SkinnedMesh#hair}, and only appears where the graphics card bends the meshes: not with a shader
 * pack, nor in 1.12.2 and 1.16.5 without OpenGL 3.3, as on any Mac.
 *
 * @since 1.2.0
 */
public final class CreatureLook {
    /** Blocks that the longest hair measures. 0 for none. It costs less the farther it is, and nothing from a few blocks on. */
    public float fur;
    /** How much the hair lies down: from 0, straight up, to 1. */
    public float lean;
    /** Blocks that the tips of the longest hair move, because of the wind or its own speed. */
    public float swayX;
    public float swayY;
    public float swayZ;
    /**
     * Multiply the color of its coat, so that not all of a herd look the same: 1 leaves it as it is. What has a negative
     * length of {@link SkinnedMesh#hair}, like the eyes and the mouth, keeps its own: all of it from -0.3, half at -0.2. They
     * can change between one mesh and the next, for a darker mane.
     */
    public float red;
    public float green;
    public float blue;
    /** From 0 to 1: darker, flatter and shinier. */
    public float wet;
    /** From 0 to 1: how much its eyes give back the light that falls on them at night. */
    public float eyeShine;
    /** An image with the same layout as the skin and see-through where there is nothing: blood, mud. Null for none. */
    public String stain;
    /** From 0 to 1. */
    public float stained;
    /** The part of the mesh that can be stained, cut apart: where the stain has to be drawn over it, only this is. */
    public SkinnedMesh stainedPart;
    /**
     * Dust, mud or snow on the coat, from 0 to 1. It needs no image: it grows in patches and leaves the eyes and the
     * mouth clean.
     */
    public float dirt;
    /** Its color, 0xRRGGBB. */
    public int dirtColor;
    /** From 0, dust that stays on the tips of the hair, to 1, mud that covers it and sticks it together. */
    public float mud;
    /** From 0, fresh mud, dark and shiny, to 1, dry: it has the color of {@link #dirtColor} and cracks. */
    public float dried;
    /** From where it came, in the axes of the mesh: there will be more on that side. All 0, from everywhere; 0.3 is a lot. */
    public float dirtX;
    public float dirtY;
    public float dirtZ;
    /** Blocks that its patches measure, for size 1. */
    public float dirtPatch;
    /**
     * An image with the same layout for what shows under the skin, like the ribs of a hungry animal: white stands out,
     * black sinks, and see-through leaves it as it is. Null for none.
     */
    public String relief;
    /** From 0 to 1. */
    public float reliefShown;
    /** Like {@link #stainedPart}. */
    public SkinnedMesh reliefPart;

    /** Library use only. */
    public void clean() {
        fur = swayX = swayY = swayZ = wet = eyeShine = stained = reliefShown = dirt = mud = dirtX = dirtY = dirtZ = 0;
        lean = 0.8f;
        red = green = blue = dried = 1;
        dirtPatch = 0.2f;
        stain = relief = null;
        stainedPart = reliefPart = null;
    }

    /** Library use only. */
    public void copy(CreatureLook from) {
        fur = from.fur;
        lean = from.lean;
        swayX = from.swayX;
        swayY = from.swayY;
        swayZ = from.swayZ;
        red = from.red;
        green = from.green;
        blue = from.blue;
        wet = from.wet;
        eyeShine = from.eyeShine;
        stain = from.stain;
        stained = from.stained;
        stainedPart = from.stainedPart;
        dirt = from.dirt;
        dirtColor = from.dirtColor;
        mud = from.mud;
        dried = from.dried;
        dirtX = from.dirtX;
        dirtY = from.dirtY;
        dirtZ = from.dirtZ;
        dirtPatch = from.dirtPatch;
        relief = from.relief;
        reliefShown = from.reliefShown;
        reliefPart = from.reliefPart;
    }
}
