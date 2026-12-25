package totelumarpinades.registries.api.client;

/** Receives the vertices of a mesh, four per face. Positions in blocks and texture from 0 to 1. */
@FunctionalInterface
public interface Brush {
    void vertex(float x, float y, float z, float u, float v, float nx, float ny, float nz);
}
