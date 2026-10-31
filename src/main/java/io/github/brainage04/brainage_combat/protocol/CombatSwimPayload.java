package io.github.brainage04.brainage_combat.protocol;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/**
 * Whether the legacy match the player is in allows modern swimming ({@code
 * legacy_modern_swimming}). It only has meaning under a legacy {@link CombatStatePayload}; the
 * client forgets it whenever that state changes, and without it legacy matches have no swim pose.
 * Additive: a client that does not know this payload never registers it, so the server's {@code
 * canSend} is false and it is never sent.
 */
public record CombatSwimPayload(int version, boolean modernSwimming)
        implements CustomPacketPayload {
    public static final Type<CombatSwimPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("skyport_minigames", "client_swim"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CombatSwimPayload> CODEC =
            StreamCodec.of(CombatSwimPayload::encode, CombatSwimPayload::decode);

    public CombatSwimPayload(boolean modernSwimming) {
        this(CombatProtocol.VERSION, modernSwimming);
    }

    /** Whether this may change the local player's swimming: another protocol never does. */
    public boolean supported() {
        return version == CombatProtocol.VERSION;
    }

    private static CombatSwimPayload decode(RegistryFriendlyByteBuf buffer) {
        return new CombatSwimPayload(buffer.readVarInt(), buffer.readBoolean());
    }

    private static void encode(RegistryFriendlyByteBuf buffer, CombatSwimPayload payload) {
        buffer.writeVarInt(payload.version());
        buffer.writeBoolean(payload.modernSwimming());
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
