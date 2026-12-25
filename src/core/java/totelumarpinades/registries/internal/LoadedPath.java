package totelumarpinades.registries.internal;

/** How far a line can go without touching chunks that are not loaded: a ray would load or even generate them. */
public final class LoadedPath {
    @FunctionalInterface
    public interface Chunks {
        boolean isLoaded(int x, int z);
    }

    private LoadedPath() {
    }

    /** From 0, nothing, to 1, the whole line. */
    public static double fraction(double x0, double z0, double x1, double z1, Chunks chunks) {
        int cx = (int) Math.floor(x0 / 16), cz = (int) Math.floor(z0 / 16);
        double dx = x1 - x0, dz = z1 - z0;
        double nextX = dx == 0 ? Double.POSITIVE_INFINITY : ((dx > 0 ? cx + 1 : cx) * 16.0 - x0) / dx;
        double nextZ = dz == 0 ? Double.POSITIVE_INFINITY : ((dz > 0 ? cz + 1 : cz) * 16.0 - z0) / dz;
        double t = 0;
        while (chunks.isLoaded(cx, cz)) {
            boolean alongX = nextX < nextZ;
            t = alongX ? nextX : nextZ;
            if (t >= 1) return 1;
            if (alongX) {
                cx += dx > 0 ? 1 : -1;
                nextX += Math.abs(16 / dx);
            } else {
                cz += dz > 0 ? 1 : -1;
                nextZ += Math.abs(16 / dz);
            }
        }
        return Math.max(0, t - 1e-4);
    }
}
