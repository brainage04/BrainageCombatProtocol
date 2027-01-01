package io.github.brainage04.brainage_combat.protocol;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * The bytes of protocol 2. A server and a client from different builds only agree while these stay.
 */
class PayloadWireTest {
    private static Stream<Arguments> payloads() {
        return Stream.of(
                arguments(
                        "combat state",
                        CombatStatePayload.CODEC,
                        new CombatStatePayload(2, "1.7", true, false),
                        "02" + "03312e37" + "01" + "00"),
                arguments(
                        "crouching players",
                        CombatShapePayload.CODEC,
                        new CombatShapePayload(2, new int[] {1, 300, 65537}),
                        "02" + "03" + "01" + "ac02" + "818004"),
                arguments(
                        "nobody crouching",
                        CombatShapePayload.CODEC,
                        new CombatShapePayload(2, new int[0]),
                        "02" + "00"),
                arguments(
                        "knockback",
                        CombatVelocityPayload.CODEC,
                        new CombatVelocityPayload(2, 300, (short) 1, (short) -2, (short) 31200),
                        "02" + "ac02" + "0001" + "fffe" + "79e0"),
                arguments(
                        "boat drop speed",
                        BoatDropSpeedPayload.CODEC,
                        new BoatDropSpeedPayload(2, 50, true),
                        "02" + "32" + "01"),
                tracking("first position", 0, -960000000, 3199, 959999999, -128, 90, true)
                        .apply("00" + "c6c79000" + "00000c7f" + "39386fff" + "80" + "5a" + "01"),
                tracking("move", 1, -128, 5, 127, -127, 126, false)
                        .apply("01" + "80" + "05" + "7f" + "81" + "7e" + "00"),
                tracking("turn", 2, 0, 0, 0, -128, 127, true).apply("02" + "80" + "7f" + "01"),
                tracking("move and turn", 3, 1, -2, 3, 4, -5, true)
                        .apply("03" + "01" + "fe" + "03" + "04" + "fb" + "01"),
                tracking("teleport", 4, 1, -2, 3, 4, -5, false)
                        .apply("04" + "00000001" + "fffffffe" + "00000003" + "04" + "fb" + "00"),
                tracking("head", 5, 0, 0, 0, 127, 0, false).apply("05" + "7f"),
                tracking("velocity", 6, -31200, 3200, 31200, 0, 0, false)
                        .apply("06" + "8620" + "0c80" + "79e0"));
    }

    private static Function<String, Arguments> tracking(
            final String name,
            final int kind,
            final int x,
            final int y,
            final int z,
            final int yaw,
            final int pitch,
            final boolean onGround) {
        final CombatTrackingPayload payload =
                new CombatTrackingPayload(
                        2, 300, kind, x, y, z, (byte) yaw, (byte) pitch, onGround);
        return bytes ->
                arguments(
                        "tracking: " + name,
                        CombatTrackingPayload.CODEC,
                        payload,
                        "02" + "ac02" + bytes);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("payloads")
    <T> void everyPayloadKeepsItsBytesBothWays(
            final String name,
            final StreamCodec<RegistryFriendlyByteBuf, T> codec,
            final T payload,
            final String bytes) {
        assertEquals(bytes, encode(codec, payload), "sent");
        final T received = decode(codec, bytes);
        if (payload instanceof CombatShapePayload(final int version, final int[] entityIds)) {
            final CombatShapePayload shape = (CombatShapePayload) received;
            assertEquals(version, shape.version(), "received");
            assertArrayEquals(entityIds, shape.entityIds(), "received");
        } else {
            assertEquals(payload, received, "received");
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("payloads")
    <T> void aPayloadCutOffAnywhereIsRefused(
            final String name,
            final StreamCodec<RegistryFriendlyByteBuf, T> codec,
            final T payload,
            final String bytes) {
        for (int end = 0; end < bytes.length(); end += 2) {
            final String cut = bytes.substring(0, end);
            assertThrows(RuntimeException.class, () -> decode(codec, cut), cut);
        }
    }

    private static Stream<Arguments> brokenPayloads() {
        return Stream.of(
                arguments(
                        "a tracking update of an unknown kind",
                        CombatTrackingPayload.CODEC,
                        "02" + "ac02" + "07" + "00000000"),
                arguments(
                        "a combat mode longer than 16 letters",
                        CombatStatePayload.CODEC,
                        "02" + "11" + "61".repeat(17) + "0000"),
                arguments(
                        "a player list longer than the payload",
                        CombatShapePayload.CODEC,
                        "02" + "ffffffff07" + "01"));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("brokenPayloads")
    <T> void aBrokenPayloadIsRefused(
            final String name,
            final StreamCodec<RegistryFriendlyByteBuf, T> codec,
            final String bytes) {
        assertThrows(RuntimeException.class, () -> decode(codec, bytes));
    }

    private static <T> String encode(
            final StreamCodec<RegistryFriendlyByteBuf, T> codec, final T payload) {
        final RegistryFriendlyByteBuf buffer = buffer(new byte[0]);
        codec.encode(buffer, payload);
        return ByteBufUtil.hexDump(buffer);
    }

    private static <T> T decode(
            final StreamCodec<RegistryFriendlyByteBuf, T> codec, final String bytes) {
        final RegistryFriendlyByteBuf buffer = buffer(ByteBufUtil.decodeHexDump(bytes));
        final T payload = codec.decode(buffer);
        assertEquals(0, buffer.readableBytes(), "bytes left over");
        return payload;
    }

    private static RegistryFriendlyByteBuf buffer(final byte[] bytes) {
        return new RegistryFriendlyByteBuf(
                Unpooled.buffer().writeBytes(bytes), RegistryAccess.EMPTY);
    }
}
