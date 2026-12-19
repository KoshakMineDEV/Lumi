package cn.nukkit.network.rcon;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import org.junit.jupiter.api.Test;

class RCONServerTest {

    @Test
    void closesConnectionOnMalformedPacket() throws Exception {
        RCONServer server = new RCONServer("127.0.0.1", 0, "password");
        Field serverChannelField = RCONServer.class.getDeclaredField("serverChannel");
        serverChannelField.setAccessible(true);
        Field selectorField = RCONServer.class.getDeclaredField("selector");
        selectorField.setAccessible(true);
        ServerSocketChannel serverChannel = (ServerSocketChannel) serverChannelField.get(server);
        Selector selector = (Selector) selectorField.get(server);
        SocketChannel client = null;
        SocketChannel accepted = null;

        try {
            int port = serverChannel.socket().getLocalPort();
            client = SocketChannel.open(new InetSocketAddress("127.0.0.1", port));
            for (int attempt = 0; attempt < 20 && accepted == null; attempt++) {
                selector.select(100);
                accepted = serverChannel.accept();
            }
            assertNotNull(accepted);
            accepted.configureBlocking(false);
            SelectionKey key = accepted.register(selector, SelectionKey.OP_READ);

            ByteBuffer invalid = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN);
            invalid.putInt(0).flip();
            while (invalid.hasRemaining()) {
                client.write(invalid);
            }
            selector.select(1000);

            Method read = RCONServer.class.getDeclaredMethod("read", SelectionKey.class);
            read.setAccessible(true);
            read.invoke(server, key);

            assertFalse(accepted.isOpen());
        } finally {
            if (client != null) {
                client.close();
            }
            if (accepted != null) {
                accepted.close();
            }
            selector.close();
            serverChannel.close();
        }
    }
}
