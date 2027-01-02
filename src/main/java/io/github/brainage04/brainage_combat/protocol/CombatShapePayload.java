package io.github.brainage04.brainage_combat.protocol;

import io.netty.handler.codec.DecoderException;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record CombatShapePayload(int version, int[] entityIds) implements CustomPacketPayload {
    public static final Type<CombatShapePayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("skyport_minigames", "combat_shape"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CombatShapePayload> CODEC =
            StreamCodec.of(CombatShapePayload::encode, CombatShapePayload::decode);

    public boolean supported() {
        return this.version == CombatProtocol.VERSION;
    }

    private static CombatShapePayload decode(final RegistryFriendlyByteBuf buffer) {
        final int version = buffer.readVarInt();
        final int count = buffer.readVarInt();
        final int remaining = buffer.readableBytes();
        if (count < 0) {
            throw new DecoderException(
                    "CombatShapePayload entityIds length " + count + " is negative");
        }
        if (count > remaining) {
            throw new DecoderException(
                    "CombatShapePayload entityIds length " + count + " exceeds " + remaining);
        }
        final int[] entityIds = new int[count];
        for (int i = 0; i < count; i++) {
            entityIds[i] = buffer.readVarInt();
        }
        return new CombatShapePayload(version, entityIds);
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
