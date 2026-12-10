package io.github.brainage04.brainage_combat.protocol;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record CombatShapePayload(int version, int[] entityIds) implements CustomPacketPayload {
    public static final Type<CombatShapePayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("skyport_minigames", "combat_shape"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CombatShapePayload> CODEC =
            StreamCodec.of(CombatShapePayload::encode, CombatShapePayload::decode);

    private static CombatShapePayload decode(final RegistryFriendlyByteBuf buffer) {
        return new CombatShapePayload(buffer.readVarInt(), buffer.readVarIntArray());
    }

    private static void encode(
            final RegistryFriendlyByteBuf buffer, final CombatShapePayload payload) {
        buffer.writeVarInt(payload.version());
        buffer.writeVarIntArray(payload.entityIds());
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
