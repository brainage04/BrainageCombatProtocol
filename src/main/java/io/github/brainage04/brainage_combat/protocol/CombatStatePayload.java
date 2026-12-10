package io.github.brainage04.brainage_combat.protocol;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record CombatStatePayload(
        int version, String mode, boolean noAttackCooldown, boolean attackWhileUsing)
        implements CustomPacketPayload {
    private static final int MAX_MODE_LENGTH = 16;

    public static final Type<CombatStatePayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("skyport_minigames", "client_combat"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CombatStatePayload> CODEC =
            new StreamCodec<>() {
                @Override
                public CombatStatePayload decode(final RegistryFriendlyByteBuf buffer) {
                    return new CombatStatePayload(
                            buffer.readVarInt(),
                            buffer.readUtf(MAX_MODE_LENGTH),
                            buffer.readBoolean(),
                            buffer.readBoolean());
                }

                @Override
                public void encode(
                        final RegistryFriendlyByteBuf buffer, final CombatStatePayload state) {
                    buffer.writeVarInt(state.version());
                    buffer.writeUtf(state.mode(), MAX_MODE_LENGTH);
                    buffer.writeBoolean(state.noAttackCooldown());
                    buffer.writeBoolean(state.attackWhileUsing());
                }
            };

    public boolean supported() {
        return this.version == CombatProtocol.VERSION
                && (this.mode.equals("26.3")
                        ? !this.noAttackCooldown && !this.attackWhileUsing
                        : this.mode.equals("1.7"));
    }

    @Override
    public Type<CombatStatePayload> type() {
        return TYPE;
    }
}
