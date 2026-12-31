//? if <1.9 {
package net.minecraft.network.datasync;

/** What the older versions can keep of each kind: they have no booleans. */
public final class DataSerializer<T> {
    final boolean flag;

    DataSerializer(boolean flag) {
        this.flag = flag;
    }

    public Object toOld(Object value) {
        return flag ? (Object) (byte) ((Boolean) value ? 1 : 0) : value;
    }

    public Object fromOld(Object value) {
        return flag ? (Object) (((Byte) value) != 0) : value;
    }
}
//?}
