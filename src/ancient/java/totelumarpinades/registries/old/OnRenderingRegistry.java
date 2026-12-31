//? if <1.8.9 {
package totelumarpinades.registries.old;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraftforge.fml.client.registry.IRenderFactory;
import net.minecraftforge.fml.client.registry.RenderingRegistry;

import java.util.ArrayList;
import java.util.List;

public final class OnRenderingRegistry {
    private static final List<Runnable> WAITING = new ArrayList<>();
    private static boolean ready;

    private OnRenderingRegistry() {
    }

    // The game makes what draws the entities after the first steps of the mods.
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void registerEntityRenderingHandler(Class type, IRenderFactory factory) {
        WAITING.add(() -> {
            RenderManager all = /*? if >=1.8 {*/Minecraft.getMinecraft().getRenderManager()/*?} else {*//*RenderManager.instance*//*?}*/;
            Render r = factory.createRenderFor(all);
            RenderingRegistry.registerEntityRenderingHandler(type, r);
            /*? if <1.8 {*/r.setRenderManager(all);/*?}*/
            all.entityRenderMap.put(type, r);
        });
        if (ready) make();
    }

    /** When it is there. */
    public static void make() {
        ready = true;
        WAITING.forEach(Runnable::run);
        WAITING.clear();
    }
}
//?}
