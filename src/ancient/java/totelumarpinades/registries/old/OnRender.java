//? if <1.9 {
package totelumarpinades.registries.old;

import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;

public final class OnRender {
    private OnRender() {
    }

    public static int getTeamColor(Render r, Entity e) {
        return 0xFFFFFF;
    }
}
//?}
