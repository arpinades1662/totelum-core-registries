package totelumarpinades.registries.internal;

/** Checks ids early, with a clear message, instead of failing deep inside the game. */
public final class Names {
    private Names() {
    }

    public static String checkModId(String id) {
        if (id == null || !id.matches("[a-z][a-z0-9_]{1,63}")) throw new IllegalArgumentException("Bad mod id: " + id);
        return id;
    }

    public static String checkPath(String path) {
        if (path == null || !path.matches("[a-z0-9_./-]+")) throw new IllegalArgumentException("Bad name (use a-z, 0-9 and _): " + path);
        return path;
    }

    public static String checkId(String id) {
        if (id == null || !id.matches("[a-z0-9_.-]+:[a-z0-9_./-]+")) throw new IllegalArgumentException("Bad id: " + id);
        return id;
    }

    public static String id(String modId, String path) {
        return modId + ":" + checkPath(path);
    }
}