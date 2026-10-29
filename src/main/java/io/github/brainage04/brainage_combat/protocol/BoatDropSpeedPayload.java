package io.github.brainage04.brainage_combat.protocol;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/**
 * The share of vanilla's air drag a racer's own boat keeps through the air ({@code boat_air_drag}),
 * and whether the client applies it: the boat moves on the driver's client, so only the client can
 * change the fall itself. Additive: a client that does not know this payload never registers it, so
 * the server's {@code canSend} is false and it is never sent.
 */
public record BoatDropSpeedPayload(int version, int percent, boolean active)
        implements CustomPacketPayload {
    public static final Type<BoatDropSpeedPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("skyport_minigames", "boat_drop_speed"));
    public static final StreamCodec<RegistryFriendlyByteBuf, BoatDropSpeedPayload> CODEC =
            StreamCodec.of(BoatDropSpeedPayload::encode, BoatDropSpeedPayload::decode);

    public BoatDropSpeedPayload(int percent, boolean active) {
        this(CombatProtocol.VERSION, percent, active);
    }

    /** Whether this may change the local boat: a payload from another protocol never does. */
    public boolean supported() {
        return version == CombatProtocol.VERSION && percent >= 0 && percent <= 100;
    }

    private static BoatDropSpeedPayload decode(RegistryFriendlyByteBuf buffer) {
        return new BoatDropSpeedPayload(
                buffer.readVarInt(), buffer.readVarInt(), buffer.readBoolean());
    }

    private static void encode(RegistryFriendlyByteBuf buffer, BoatDropSpeedPayload payload) {
        buffer.writeVarInt(payload.version());
        buffer.writeVarInt(payload.percent());
        buffer.writeBoolean(payload.active());
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
