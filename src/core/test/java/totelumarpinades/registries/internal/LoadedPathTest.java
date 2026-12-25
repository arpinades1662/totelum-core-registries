package totelumarpinades.registries.internal;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoadedPathTest {
    @Test
    void wholeLineWhenEverythingIsLoaded() {
        assertEquals(1, LoadedPath.fraction(0.5, 0.5, 200, -300, (x, z) -> true));
        assertEquals(1, LoadedPath.fraction(3, 3, 3, 3, (x, z) -> true));
        assertEquals(1, LoadedPath.fraction(-0.5, 8, -0.5, 200, (x, z) -> true));
    }

    @Test
    void nothingFromAChunkThatIsNotLoaded() {
        assertEquals(0, LoadedPath.fraction(8, 8, 100, 8, (x, z) -> false));
    }

    @Test
    void stopsAtTheBorder() {
        // Loaded up to x = 32, from x = 0 to 64.
        assertEquals(0.5, LoadedPath.fraction(0, 8, 64, 8, (x, z) -> x < 2), 0.001);
        assertEquals(0.5, LoadedPath.fraction(0.0001, 8, -64, 8, (x, z) -> x >= -2), 0.001);
    }

    @Test
    void neverTouchesAChunkThatIsNotLoaded() {
        Random r = new Random(7);
        for (int i = 0; i < 2000; i++) {
            double x0 = r.nextDouble() * 60 - 30, z0 = r.nextDouble() * 60 - 30, x1 = r.nextDouble() * 500 - 250, z1 = r.nextDouble() * 500 - 250;
            LoadedPath.Chunks near = (x, z) -> Math.abs(x) <= 4 && Math.abs(z) <= 4;
            double k = LoadedPath.fraction(x0, z0, x1, z1, near);
            assertTrue(k >= 0 && k <= 1);
            for (int j = 0; j <= 400; j++) {
                double t = k * j / 400, x = x0 + (x1 - x0) * t, z = z0 + (z1 - z0) * t;
                assertTrue(near.isLoaded((int) Math.floor(x / 16), (int) Math.floor(z / 16)), x0 + " " + z0 + " " + x1 + " " + z1 + " at " + t);
            }
        }
    }
}
