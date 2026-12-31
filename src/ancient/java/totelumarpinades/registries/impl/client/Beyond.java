//? if <1.8 {
package totelumarpinades.registries.impl.client;

import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.RenderManager;
import totelumarpinades.registries.impl.ModCreature;

/** Here the game goes through all the creatures, wherever they are: it is enough with not drawing the ones that are not seen. */
final class Beyond {
    private static Frustum sight;

    private Beyond() {
    }

    static void tick() {
    }

    /** Before each frame. */
    static void next() {
        sight = null;
    }

    /** @param x, y, z from the camera: it is at 0 when it is drawn on a screen */
    static boolean seen(ModCreature e, double x, double y, double z) {
        if (x == 0 && y == 0 && z == 0 || Lens.shaded()) return true;
        RenderManager m = RenderManager.instance;
        if (sight == null) {
            sight = new Frustum();
            sight.setPosition(m.viewerPosX, m.viewerPosY, m.viewerPosZ);
        }
        return sight.isBoundingBoxInFrustum(e.sight());
    }
}
//?}
