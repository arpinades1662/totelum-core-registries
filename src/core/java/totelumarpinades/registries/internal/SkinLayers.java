package totelumarpinades.registries.internal;

import totelumarpinades.registries.api.client.CreatureDrawer;
import totelumarpinades.registries.api.client.CreatureLook;
import totelumarpinades.registries.api.client.CreatureView;
import totelumarpinades.registries.api.client.SkinnedMesh;

/**
 * What a drawer asks for, turned into the few things that each version of the game does its own way.
 *
 * @param <T> how the game calls a texture
 */
public abstract class SkinLayers<T> implements CreatureDrawer.Layers {
    /** Layers of fur, at most: one per pixel that it sticks out. */
    private static final int MOST_LAYERS = 22;

    protected final CreatureLook look = new CreatureLook();
    /** The creature that is being drawn. */
    protected CreatureView view;
    private boolean quick;
    private float dark;
    private boolean shaded;
    private boolean drawn;

    /**
     * @param quick the graphics card can bend the meshes now
     * @param dark  how strong the shadows are from here, from 0 to 1
     */
    protected final void begin(CreatureView view, boolean quick, float dark) {
        this.view = view;
        this.quick = quick;
        this.dark = dark;
        shaded = drawn = false;
        look.clean();
    }

    /** Nothing here keeps a world that the player has left. */
    protected final void end() {
        view = null;
    }

    /** Whether it needs the round shadow of the game. While its texture is on its way there is nothing to see, so it has no shadow either. */
    public final boolean round() {
        return drawn && !shaded;
    }

    /** Null until it can be seen. Asking is what brings it. @param side how many pixels a side it needs */
    protected abstract T texture(String id, boolean exact, int side);

    /** If the mesh is in the graphics card. Asking is what sends it. */
    protected abstract boolean sent(SkinnedMesh mesh);

    /**
     * The graphics card bends it.
     *
     * @param layers of fur over the skin
     * @param loose  strips with see-through edges
     */
    protected abstract void card(SkinnedMesh mesh, T texture, float[] matrices, int layers, boolean loose, int side);

    /** The processor bends it. @param alpha 1 for the skin itself, less for what goes over it */
    protected abstract void bend(SkinnedMesh mesh, T texture, float[] matrices, float alpha);

    protected abstract void shade(float x, float z, float along, float across, float yaw, float strength);

    @Override
    public final boolean quick() {
        return quick;
    }

    @Override
    public final CreatureLook look() {
        return look;
    }

    @Override
    public final boolean ready(SkinnedMesh mesh, String texture) {
        // Both are asked for at once, not one after the other.
        boolean read = texture(texture, false, side(mesh)) != null, sent = mesh == null || !quick || !MeshBytes.fits(mesh) || sent(mesh);
        return read && sent;
    }

    /** How many pixels a side its images need to look sharp from here, with room to spare. */
    private int side(SkinnedMesh mesh) {
        return (int) Math.max(1, Math.min(4096, view.pixels * view.size * (mesh == null ? 8 : 2 * mesh.spread)));
    }

    @Override
    public final void skin(SkinnedMesh mesh, String texture, float[] matrices) {
        int side = side(mesh);
        T t = texture(texture, false, side);
        if (t == null) return;
        drawn = true;
        if (quick && MeshBytes.fits(mesh)) {
            float tall = look.fur * view.size * view.pixels;
            card(mesh, t, matrices, mesh.hair == null || tall < 1.2f ? 0 : Math.min(MOST_LAYERS, 2 + Math.round(tall * 0.8f)), false, side);
            return;
        }
        bend(mesh, t, matrices, 1);
        if (look.relief != null && look.reliefPart != null && look.reliefShown > 0.004f) over(look.reliefPart, texture(look.relief, true, side), matrices, Math.min(1, look.reliefShown) * 0.45f);
        if (look.stain != null && look.stainedPart != null && look.stained > 0.004f) over(look.stainedPart, texture(look.stain, false, side), matrices, Math.min(0.999f, look.stained));
    }

    private void over(SkinnedMesh part, T texture, float[] matrices, float alpha) {
        if (texture != null) bend(part, texture, matrices, alpha);
    }

    @Override
    public final void locks(SkinnedMesh mesh, String texture, float[] matrices) {
        int side = side(mesh);
        T t = texture(texture, false, side);
        if (t == null) return;
        drawn = true;
        if (quick && MeshBytes.fits(mesh)) card(mesh, t, matrices, 0, true, side);
        else bend(mesh, t, matrices, 1);
    }

    @Override
    public final void shadow(float x, float z, float along, float across, float yaw, float strength) {
        shaded = true;
        if (dark * strength >= 0.02f) shade(x, z, along, across, yaw, strength * dark);
    }
}
