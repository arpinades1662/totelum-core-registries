//? if <1.9 {
package totelumarpinades.registries.old;

import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.IChunkProvider;

public final class OnIChunkProvider {
    private OnIChunkProvider() {
    }

    public static Chunk getLoadedChunk(IChunkProvider all, int x, int z) {
        return all.chunkExists(x, z) ? all.provideChunk(x, z) : null;
    }
}
//?}
