package io.github.brainage04.brainage_combat.protocol;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record CombatSwimPayload(int version, boolean modernSwimming)
        implements CustomPacketPayload {
    public static final Type<CombatSwimPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("skyport_minigames", "client_swim"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CombatSwimPayload> CODEC =
            StreamCodec.of(CombatSwimPayload::encode, CombatSwimPayload::decode);

    public CombatSwimPayload(final boolean modernSwimming) {
        this(CombatProtocol.VERSION, modernSwimming);
    }

    public boolean supported() {
        return this.version == CombatProtocol.VERSION;
    }

    private static CombatSwimPayload decode(final RegistryFriendlyByteBuf buffer) {
        return new CombatSwimPayload(buffer.readVarInt(), buffer.readBoolean());
    }

    private static void encode(
            final RegistryFriendlyByteBuf buffer, final CombatSwimPayload payload) {
        buffer.writeVarInt(payload.version());
        buffer.writeBoolean(payload.modernSwimming());
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
