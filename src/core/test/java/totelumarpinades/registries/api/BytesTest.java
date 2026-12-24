package totelumarpinades.registries.api;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BytesTest {
    @Test
    void readsBackWhatWasWritten() {
        UUID id = UUID.randomUUID();
        ByteReader r = new ByteReader(new ByteWriter()
                .writeByte(-3).writeBoolean(true).writeInt(Integer.MIN_VALUE).writeLong(-1234567890123L)
                .writeVarInt(300).writeVarInt(-1).writeFloat(1.5F).writeDouble(Math.PI)
                .writeString("ñandú ✔").writeBytes(new byte[]{1, 2, 3}).writeUuid(id).toByteArray());
        assertEquals(-3, r.readByte());
        assertTrue(r.readBoolean());
        assertEquals(Integer.MIN_VALUE, r.readInt());
        assertEquals(-1234567890123L, r.readLong());
        assertEquals(300, r.readVarInt());
        assertEquals(-1, r.readVarInt());
        assertEquals(1.5F, r.readFloat());
        assertEquals(Math.PI, r.readDouble());
        assertEquals("ñandú ✔", r.readString());
        assertArrayEquals(new byte[]{1, 2, 3}, r.readBytes());
        assertEquals(id, r.readUuid());
        assertEquals(0, r.remaining());
    }

    @Test
    void rejectsBrokenMessages() {
        assertThrows(IllegalArgumentException.class, () -> new ByteReader(new byte[2]).readInt());
        // Says it carries far more bytes than it does.
        byte[] lying = new ByteWriter().writeVarInt(Integer.MAX_VALUE).toByteArray();
        assertThrows(IllegalArgumentException.class, () -> new ByteReader(lying).readBytes());
        byte[] negative = new ByteWriter().writeVarInt(-5).toByteArray();
        assertThrows(IllegalArgumentException.class, () -> new ByteReader(negative).readString());
        byte[] endless = {-1, -1, -1, -1, -1, -1};
        assertThrows(IllegalArgumentException.class, () -> new ByteReader(endless).readVarInt());
    }
}