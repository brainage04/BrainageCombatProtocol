package io.github.brainage04.brainage_combat.protocol;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record BoatDropSpeedPayload(int version, int percent, boolean active)
        implements CustomPacketPayload {
    private static final int MAX_PERCENT = 100;

    public static final Type<BoatDropSpeedPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("skyport_minigames", "boat_drop_speed"));
    public static final StreamCodec<RegistryFriendlyByteBuf, BoatDropSpeedPayload> CODEC =
            StreamCodec.of(BoatDropSpeedPayload::encode, BoatDropSpeedPayload::decode);

    public BoatDropSpeedPayload(final int percent, final boolean active) {
        this(CombatProtocol.VERSION, percent, active);
    }

    public boolean supported() {
        return this.version == CombatProtocol.VERSION
                && this.percent >= 0
                && this.percent <= MAX_PERCENT;
    }

    private static BoatDropSpeedPayload decode(final RegistryFriendlyByteBuf buffer) {
        return new BoatDropSpeedPayload(
                buffer.readVarInt(), buffer.readVarInt(), buffer.readBoolean());
    }

    private static void encode(
            final RegistryFriendlyByteBuf buffer, final BoatDropSpeedPayload payload) {
        buffer.writeVarInt(payload.version());
        buffer.writeVarInt(payload.percent());
        buffer.writeBoolean(payload.active());
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
