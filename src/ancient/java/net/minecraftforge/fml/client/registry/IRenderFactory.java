//? if <1.8.9 {
package net.minecraftforge.fml.client.registry;

import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;

/** Makes the renderer once the game has where to put it. */
public interface IRenderFactory<T extends Entity> {
    Render<? super T> createRenderFor(RenderManager manager);
}
//?}
