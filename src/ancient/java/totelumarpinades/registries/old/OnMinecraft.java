//? if <1.9 {
package totelumarpinades.registries.old;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Timer;
import net.minecraftforge.fml.relauncher.ReflectionHelper;
import java.lang.reflect.Field;

public final class OnMinecraft {
    private OnMinecraft() {
    }

    private static final Field TIMER = ReflectionHelper.findField(Minecraft.class, "field_71428_T", "timer");

    public static float getRenderPartialTicks(Minecraft mc) {
        try {
            return ((Timer) TIMER.get(mc)).renderPartialTicks;
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }
}
//?}
