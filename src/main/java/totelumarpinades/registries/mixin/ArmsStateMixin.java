//? if >=1.21.2 {
/*package totelumarpinades.registries.mixin;

import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import totelumarpinades.registries.impl.client.PosedArms;

@Mixin(HumanoidRenderState.class)
abstract class ArmsStateMixin implements PosedArms {
    @Unique
    private float[] totelumregistries$arms;

    @Override
    public float[] totelumregistries$arms() {
        return totelumregistries$arms;
    }

    @Override
    public void totelumregistries$arms(float[] arms) {
        totelumregistries$arms = arms;
    }
}
*///?}