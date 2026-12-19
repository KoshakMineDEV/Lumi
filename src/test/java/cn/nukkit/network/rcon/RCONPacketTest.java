package cn.nukkit.network.rcon;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import org.junit.jupiter.api.Test;

class RCONPacketTest {

    private static ByteBuffer packetWithSize(int size) {
        ByteBuffer buffer = ByteBuffer.allocate(4 + 10).order(ByteOrder.LITTLE_ENDIAN);
        buffer.putInt(size);
        buffer.putInt(1);
        buffer.putInt(2);
        buffer.put(new byte[2]);
        buffer.flip();
        return buffer;
    }

    @Test
    void rejectsSizeBelowHeader() {
        assertThrows(IOException.class, () -> new RCONPacket(packetWithSize(9)));
    }

    @Test
    void rejectsNegativeSize() {
        assertThrows(IOException.class, () -> new RCONPacket(packetWithSize(-65524)));
    }

    @Test
    void rejectsTooLargeSize() {
        assertThrows(IOException.class, () -> new RCONPacket(packetWithSize(250001)));
    }

    @Test
    void acceptsMinimumValidSize() throws IOException {
        RCONPacket packet = new RCONPacket(packetWithSize(10));

        assertEquals(1, packet.getId());
        assertEquals(2, packet.getType());
        assertEquals(0, packet.getPayload().length);
    }
}
