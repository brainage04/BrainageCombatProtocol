package io.github.brainage04.brainage_combat.protocol;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import io.netty.handler.codec.DecoderException;
import io.netty.handler.codec.EncoderException;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;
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

    @Test
    void aNegativePlayerListIsRefusedAsADecoderError() {
        assertThrows(
                DecoderException.class,
                () -> decode(CombatShapePayload.CODEC, "02" + "ffffffff0f"));
    }

    @Test
    void payloadsFromAnotherProtocolAreNotSupported() {
        final int otherVersion = CombatProtocol.VERSION + 1;
        assertFalse(new CombatStatePayload(otherVersion, "1.7", false, false).supported());
        assertFalse(new CombatShapePayload(otherVersion, new int[] {1}).supported());
        final CombatVelocityPayload velocity =
                new CombatVelocityPayload(otherVersion, 1, (short) 0, (short) 0, (short) 0);
        assertFalse(velocity.supported());
        final CombatTrackingPayload tracking =
                new CombatTrackingPayload(
                        otherVersion,
                        1,
                        CombatTrackingPayload.POSITION,
                        0,
                        0,
                        0,
                        (byte) 0,
                        (byte) 0,
                        false);
        assertFalse(tracking.valid());
        assertFalse(new BoatDropSpeedPayload(otherVersion, 50, true).supported());
        assertTrue(new CombatShapePayload(CombatProtocol.VERSION, new int[0]).supported());
        final CombatVelocityPayload current =
                new CombatVelocityPayload(
                        CombatProtocol.VERSION, 1, (short) 0, (short) 0, (short) 0);
        assertTrue(current.supported());
    }

    @Test
    void combatStateIsSupportedOnlyForKnownModes() {
        assertTrue(state("26.3", false, false).supported());
        assertFalse(state("26.3", true, false).supported());
        assertFalse(state("26.3", false, true).supported());
        assertTrue(state("1.7", true, true).supported());
        assertFalse(state("1.8", false, false).supported());
        assertFalse(state(null, false, false).supported());
    }

    @Test
    void boatDropSpeedAcceptsOnlyWholePercents() {
        assertTrue(new BoatDropSpeedPayload(0, false).supported());
        assertTrue(new BoatDropSpeedPayload(100, true).supported());
        assertFalse(new BoatDropSpeedPayload(-1, true).supported());
        assertFalse(new BoatDropSpeedPayload(101, true).supported());
    }

    @Test
    void trackingValidityMatchesEachKindsWireRange() {
        assertTrue(tracked(CombatTrackingPayload.POSITION, -128, 0, 127).valid());
        assertTrue(tracked(CombatTrackingPayload.POSITION_ROTATION, 127, -128, 0).valid());
        assertFalse(tracked(CombatTrackingPayload.POSITION, 128, 0, 0).valid());
        assertFalse(tracked(CombatTrackingPayload.POSITION_ROTATION, 0, 0, -129).valid());
        final CombatTrackingPayload maxVelocity =
                tracked(CombatTrackingPayload.VELOCITY, Short.MIN_VALUE, 0, Short.MAX_VALUE);
        assertTrue(maxVelocity.valid());
        assertFalse(tracked(CombatTrackingPayload.VELOCITY, Short.MAX_VALUE + 1, 0, 0).valid());
        assertFalse(tracked(CombatTrackingPayload.VELOCITY, 0, Short.MIN_VALUE - 1, 0).valid());
        final CombatTrackingPayload initial =
                tracked(CombatTrackingPayload.INITIAL, Integer.MIN_VALUE, 0, Integer.MAX_VALUE);
        assertTrue(initial.valid());
        final CombatTrackingPayload teleport =
                tracked(CombatTrackingPayload.TELEPORT, Integer.MIN_VALUE, 0, Integer.MAX_VALUE);
        assertTrue(teleport.valid());
        assertTrue(tracked(CombatTrackingPayload.HEAD, 0, 0, 0).valid());
        assertFalse(tracked(-1, 0, 0, 0).valid());
        assertFalse(tracked(CombatTrackingPayload.VELOCITY + 1, 0, 0, 0).valid());
    }

    @Test
    void outOfRangeTrackingUpdatesCannotWrapOrLeaveAPartialFrame() {
        final RegistryFriendlyByteBuf output = buffer(new byte[0]);
        try {
            for (CombatTrackingPayload update :
                    List.of(
                            tracked(CombatTrackingPayload.POSITION, 128, 0, 0),
                            tracked(CombatTrackingPayload.POSITION_ROTATION, 0, -129, 0),
                            tracked(CombatTrackingPayload.VELOCITY, 0, 0, 32768),
                            tracked(256, 0, 0, 0))) {
                assertThrows(
                        EncoderException.class,
                        () -> CombatTrackingPayload.CODEC.encode(output, update));
                assertEquals(0, output.writerIndex());
            }
        } finally {
            output.release();
        }
    }

    @Test
    void velocityQuantizationClampsBeforeScaling() {
        final CombatVelocityPayload payload =
                CombatVelocityPayload.fromMovement(7, new Vec3(100.0, -100.0, 1.0));
        assertEquals(CombatProtocol.VERSION, payload.version());
        assertEquals(31200, payload.x());
        assertEquals(-31200, payload.y());
        assertEquals(8000, payload.z());
        assertEquals(3.9, payload.movement().x, 1.0e-9);
        assertEquals(-3.9, payload.movement().y, 1.0e-9);
        assertEquals(1.0, payload.movement().z, 1.0e-9);
    }

    private static CombatStatePayload state(
            final String mode, final boolean noAttackCooldown, final boolean attackWhileUsing) {
        return new CombatStatePayload(
                CombatProtocol.VERSION, mode, noAttackCooldown, attackWhileUsing);
    }

    private static CombatTrackingPayload tracked(
            final int kind, final int x, final int y, final int z) {
        return new CombatTrackingPayload(
                CombatProtocol.VERSION, 1, kind, x, y, z, (byte) 0, (byte) 0, false);
    }

    private static <T> String encode(
            final StreamCodec<RegistryFriendlyByteBuf, T> codec, final T payload) {
        final RegistryFriendlyByteBuf buffer = buffer(new byte[0]);
        try {
            codec.encode(buffer, payload);
            return ByteBufUtil.hexDump(buffer);
        } finally {
            buffer.release();
        }
    }

    private static <T> T decode(
            final StreamCodec<RegistryFriendlyByteBuf, T> codec, final String bytes) {
        final RegistryFriendlyByteBuf buffer = buffer(ByteBufUtil.decodeHexDump(bytes));
        try {
            final T payload = codec.decode(buffer);
            assertEquals(0, buffer.readableBytes(), "bytes left over");
            return payload;
        } finally {
            buffer.release();
        }
    }

    private static RegistryFriendlyByteBuf buffer(final byte[] bytes) {
        return new RegistryFriendlyByteBuf(
                Unpooled.buffer().writeBytes(bytes), RegistryAccess.EMPTY);
    }
}
