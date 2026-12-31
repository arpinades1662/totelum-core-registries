//? if <1.9 {
package net.minecraft.network.datasync;

public final class DataSerializers {
    public static final DataSerializer<Byte> BYTE = new DataSerializer<>(false);
    public static final DataSerializer<Integer> VARINT = new DataSerializer<>(false);
    public static final DataSerializer<Float> FLOAT = new DataSerializer<>(false);
    public static final DataSerializer<String> STRING = new DataSerializer<>(false);
    public static final DataSerializer<Boolean> BOOLEAN = new DataSerializer<>(true);

    private DataSerializers() {
    }
}
//?}
