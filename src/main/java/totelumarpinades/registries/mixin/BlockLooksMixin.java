//? if fabric && <1.14.4 {
/*package totelumarpinades.registries.mixin;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

// The game keeps them to itself, and this Fabric API has no way to them.
@Mixin(Block.Properties.class)
public interface BlockLooksMixin {
    @Invoker("lightLevel")
    Block.Properties totelumregistries$light(int light);

    @Invoker("sound")
    Block.Properties totelumregistries$sound(SoundType sound);
}
*///?}
