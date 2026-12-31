//? if <1.9 {
package totelumarpinades.registries.impl.client;

/** Matrices of four by four, by columns, as OpenGL takes them. */
final class Mats {
    private Mats() {
    }

    static float[] one() {
        return scale(1, 1, 1);
    }

    static float[] scale(float x, float y, float z) {
        return new float[]{x, 0, 0, 0, 0, y, 0, 0, 0, 0, z, 0, 0, 0, 0, 1};
    }

    static float[] move(float x, float y, float z) {
        return new float[]{1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, x, y, z, 1};
    }

    /** In degrees, around an axis of length one, as glRotate. */
    static float[] turn(float degrees, float x, float y, float z) {
        double a = Math.toRadians(degrees);
        float c = (float) Math.cos(a), s = (float) Math.sin(a), k = 1 - c;
        return new float[]{x * x * k + c, y * x * k + z * s, z * x * k - y * s, 0, x * y * k - z * s, y * y * k + c, z * y * k + x * s, 0,
                x * z * k + y * s, y * z * k - x * s, z * z * k + c, 0, 0, 0, 0, 1};
    }

    /** The last one is the first that moves the points. */
    static float[] times(float[]... all) {
        float[] m = all[0];
        for (int n = 1; n < all.length; n++) {
            float[] b = all[n], r = new float[16];
            for (int c = 0; c < 4; c++) for (int w = 0; w < 4; w++) for (int i = 0; i < 4; i++) r[c * 4 + w] += m[i * 4 + w] * b[c * 4 + i];
            m = r;
        }
        return m;
    }
}
//?}
