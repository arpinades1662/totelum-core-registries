package totelumarpinades.registries.api;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.UUID;

/** Reads a network message, in the same order it was written. Throws if the data is too short or broken. */
public final class ByteReader {
    private final byte[] data;
    private int pos;

    public ByteReader(byte[] data) {
        this.data = data;
    }

    private int need(int count) {
        if (count < 0 || count > data.length - pos) throw new IllegalArgumentException("Broken network message");
        int at = pos;
        pos += count;
        return at;
    }

    public int remaining() {
        return data.length - pos;
    }

    public int readByte() {
        return data[need(1)];
    }

    public boolean readBoolean() {
        return readByte() != 0;
    }

    public int readInt() {
        int at = need(4);
        return (data[at] & 255) << 24 | (data[at + 1] & 255) << 16 | (data[at + 2] & 255) << 8 | data[at + 3] & 255;
    }

    public long readLong() {
        return (long) readInt() << 32 | readInt() & 0xFFFFFFFFL;
    }

    public int readVarInt() {
        int value = 0;
        for (int shift = 0; shift < 35; shift += 7) {
            int b = readByte();
            value |= (b & 0x7F) << shift;
            if ((b & 0x80) == 0) return value;
        }
        throw new IllegalArgumentException("Broken network message");
    }

    public float readFloat() {
        return Float.intBitsToFloat(readInt());
    }

    public double readDouble() {
        return Double.longBitsToDouble(readLong());
    }

    public byte[] readBytes() {
        int size = readVarInt();
        int at = need(size);
        return Arrays.copyOfRange(data, at, at + size);
    }

    public String readString() {
        return new String(readBytes(), StandardCharsets.UTF_8);
    }

    public UUID readUuid() {
        return new UUID(readLong(), readLong());
    }
}