package totelumarpinades.registries.old;

import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.util.math.Vec3d;
//? if >=1.11 {
import net.minecraftforge.fml.relauncher.ReflectionHelper;
//?}

public final class OnActiveRenderInfo {
    private OnActiveRenderInfo() {
    }

    /** Seen from the feet of whoever looks. */
    public static Vec3d getCameraPosition() {
        //? if >=1.11 {
        return ReflectionHelper.getPrivateValue(ActiveRenderInfo.class, null, "field_178811_e", "position");
        //?} else if >=1.8 {
        /*return ActiveRenderInfo.getPosition();
        *///?} else {
        /*return Vec3d.createVectorHelper(ActiveRenderInfo.objectX, ActiveRenderInfo.objectY, ActiveRenderInfo.objectZ);
        *///?}
    }
}
