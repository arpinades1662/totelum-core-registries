//? if <1.9 {
package totelumarpinades.registries.old;

import net.minecraft.entity.Entity;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializer;
import net.minecraft.network.datasync.EntityDataManager;
import java.util.HashMap;
import java.util.Map;

public final class OnEntityDataManager {
    private OnEntityDataManager() {
    }

    /** The game goes up to 31, and keeps up to 15 for its creatures and more for some of them. */
    private static final int FIRST = 16, LAST = 31;
    private static final Map<Class<?>, Integer> NEXT = new HashMap<>();

    public static synchronized DataParameter createKey(Class owner, DataSerializer kind) {
        int id = FIRST;
        for (Class<?> c = owner; c != Entity.class; c = c.getSuperclass()) id = Math.max(id, NEXT.getOrDefault(c, FIRST));
        if (id > LAST) throw new IllegalStateException(owner + " has too much to tell the clients");
        NEXT.put(owner, id + 1);
        return new DataParameter(id, kind);
    }

    public static void register(EntityDataManager all, DataParameter key, Object value) {
        all.addObject(key.getId(), key.getSerializer().toOld(value));
    }

    public static Object get(EntityDataManager all, DataParameter key) {
        Object kind = key.getSerializer();
        if (kind == net.minecraft.network.datasync.DataSerializers.VARINT) return all.getWatchableObjectInt(key.getId());
        if (kind == net.minecraft.network.datasync.DataSerializers.FLOAT) return all.getWatchableObjectFloat(key.getId());
        if (kind == net.minecraft.network.datasync.DataSerializers.STRING) return all.getWatchableObjectString(key.getId());
        return key.getSerializer().fromOld(all.getWatchableObjectByte(key.getId()));
    }

    public static void set(EntityDataManager all, DataParameter key, Object value) {
        all.updateObject(key.getId(), key.getSerializer().toOld(value));
    }
}
//?}
