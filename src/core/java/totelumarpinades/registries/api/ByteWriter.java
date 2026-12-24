package totelumarpinades.registries.api;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

/** Writes the content of a network message. */
public final class ByteWriter {
    private final ByteArrayOutputStream out = new ByteArrayOutputStream();

    public ByteWriter writeByte(int v) {
        out.write(v);
        return this;
    }

    public ByteWriter writeBoolean(boolean v) {
        return writeByte(v ? 1 : 0);
    }

    public ByteWriter writeInt(int v) {
        for (int s = 24; s >= 0; s -= 8) out.write(v >>> s);
        return this;
    }

    public ByteWriter writeLong(long v) {
        return writeInt((int) (v >>> 32)).writeInt((int) v);
    }

    /** Small positive numbers take one or two bytes. */
    public ByteWriter writeVarInt(int v) {
        while ((v & ~0x7F) != 0) {
            out.write(v & 0x7F | 0x80);
            v >>>= 7;
        }
        out.write(v);
        return this;
    }

    public ByteWriter writeFloat(float v) {
        return writeInt(Float.floatToIntBits(v));
    }

    public ByteWriter writeDouble(double v) {
        return writeLong(Double.doubleToLongBits(v));
    }

    public ByteWriter writeBytes(byte[] v) {
        writeVarInt(v.length);
        out.write(v, 0, v.length);
        return this;
    }

    public ByteWriter writeString(String v) {
        return writeBytes(v.getBytes(StandardCharsets.UTF_8));
    }

    public ByteWriter writeUuid(UUID v) {
        return writeLong(v.getMostSignificantBits()).writeLong(v.getLeastSignificantBits());
    }

    public byte[] toByteArray() {
        return out.toByteArray();
    }
}