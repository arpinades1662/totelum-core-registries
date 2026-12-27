package totelumarpinades.registries.internal;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/** Whether Iris, Oculus or OptiFine are drawing the world with a shader pack. */
public final class ShaderPacks {
    private static Object iris;
    private static Method inUse;
    private static Field loaded;
    private static boolean looked;
    private static long next;
    private static boolean now;

    private ShaderPacks() {
    }

    /** Asks again once per second. */
    public static boolean inUse() {
        long time = System.nanoTime();
        if (time < next) return now;
        next = time + 1_000_000_000L;
        if (!looked) look();
        try {
            now = iris != null && (Boolean) inUse.invoke(iris) || loaded != null && loaded.getBoolean(null);
        } catch (ReflectiveOperationException e) {
            iris = null;
            loaded = null;
            now = false;
        }
        return now;
    }

    private static void look() {
        looked = true;
        try {
            Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            inUse = api.getMethod("isShaderPackInUse");
            iris = api.getMethod("getInstance").invoke(null);
        } catch (ReflectiveOperationException | LinkageError e) {
            iris = null;
        }
        try {
            loaded = Class.forName("net.optifine.shaders.Shaders").getField("shaderPackLoaded");
        } catch (ReflectiveOperationException | LinkageError e) {
            loaded = null;
        }
    }
}
