package cn.nukkit.network;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioDatagramChannel;
import org.cloudburstmc.netty.channel.raknet.RakChannelFactory;
import org.cloudburstmc.netty.channel.raknet.config.RakChannelOption;
import org.cloudburstmc.netty.channel.raknet.config.RakServerCookieMode;
import org.cloudburstmc.netty.handler.codec.raknet.server.RakServerRateLimiter;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Regression test for {@link RakNetInterface#blockAddress(InetAddress, int)} with permanent ban timeout ({@code -1}).
 */
public class RakNetInterfaceBlockAddressTest {

    private static final InetAddress TEST_ADDRESS;

    static {
        try {
            TEST_ADDRESS = InetAddress.getByName("203.0.113.7");
        } catch (UnknownHostException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private static EventLoopGroup eventLoopGroup;
    private static Channel channel;
    private static RakServerRateLimiter rateLimiter;

    @BeforeAll
    static void setUp() {
        eventLoopGroup = new NioEventLoopGroup(1);
        ServerBootstrap bootstrap = new ServerBootstrap()
                .channelFactory(RakChannelFactory.server(NioDatagramChannel.class))
                .group(eventLoopGroup)
                .option(RakChannelOption.RAK_GUID, ThreadLocalRandom.current().nextLong())
                .option(RakChannelOption.RAK_SUPPORTED_PROTOCOLS, new int[]{11})
                .childOption(RakChannelOption.RAK_ORDERING_CHANNELS, 1)
                .option(RakChannelOption.RAK_SERVER_COOKIE_MODE, RakServerCookieMode.OFF)
                .option(RakChannelOption.RAK_PACKET_LIMIT, Integer.MAX_VALUE)
                .childHandler(new ChannelInitializer<>() {
                    @Override
                    protected void initChannel(Channel childChannel) {
                        // RakNet requires a child handler; session logic is not needed for rate limiter tests.
                    }
                });

        channel = bootstrap.bind("127.0.0.1", 0).awaitUninterruptibly().channel();
        rateLimiter = channel.pipeline().get(RakServerRateLimiter.class);
        Assertions.assertNotNull(rateLimiter, "RakServerRateLimiter must be present in the RakNet server pipeline");
    }

    @AfterAll
    static void tearDown() {
        if (channel != null) {
            channel.close().awaitUninterruptibly();
        }
        if (eventLoopGroup != null) {
            eventLoopGroup.shutdownGracefully().awaitUninterruptibly();
        }
    }

    @Test
    void blockAddress_negativeTimeout_staysBlockedAfterBlockedTick() throws Exception {
        RakNetInterface rakNetInterface = allocateRakNetInterface(channel);

        rakNetInterface.blockAddress(TEST_ADDRESS, -1);
        triggerBlockedTick(rateLimiter);

        Assertions.assertTrue(
                rateLimiter.isAddressBlocked(TEST_ADDRESS),
                "A permanent IP ban (timeout -1) must remain blocked after the RakNet blocked-address tick"
        );

        rakNetInterface.unblockAddress(TEST_ADDRESS);
    }

    private static RakNetInterface allocateRakNetInterface(Channel rakChannel) throws Exception {
        Field unsafeField = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
        unsafeField.setAccessible(true);
        sun.misc.Unsafe unsafe = (sun.misc.Unsafe) unsafeField.get(null);
        RakNetInterface rakNetInterface = (RakNetInterface) unsafe.allocateInstance(RakNetInterface.class);

        Field channelField = RakNetInterface.class.getDeclaredField("channel");
        channelField.setAccessible(true);
        channelField.set(rakNetInterface, rakChannel);

        return rakNetInterface;
    }

    private static void triggerBlockedTick(RakServerRateLimiter limiter) {
        try {
            var lookup = MethodHandles.privateLookupIn(RakServerRateLimiter.class, MethodHandles.lookup());
            var onBlockedTick = lookup.findVirtual(RakServerRateLimiter.class, "onBlockedTick", MethodType.methodType(void.class));
            onBlockedTick.invoke(limiter);
        } catch (Throwable throwable) {
            throw new AssertionError("Failed to invoke RakServerRateLimiter#onBlockedTick", throwable);
        }
    }
}