package io.github.brainage04.brainage_combat.protocol;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Connection-scoped authority. Unknown versions or modes are never gameplay permission. */
public record CombatStatePayload(
        int version, String mode, boolean noAttackCooldown, boolean attackWhileUsing)
        implements CustomPacketPayload {
    public static final Type<CombatStatePayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("brainage_minigames", "client_combat"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CombatStatePayload> CODEC =
            new StreamCodec<>() {
                @Override
                public CombatStatePayload decode(RegistryFriendlyByteBuf buffer) {
                    return new CombatStatePayload(
                            buffer.readVarInt(),
                            buffer.readUtf(16),
                            buffer.readBoolean(),
                            buffer.readBoolean());
                }

                @Override
                public void encode(RegistryFriendlyByteBuf buffer, CombatStatePayload state) {
                    buffer.writeVarInt(state.version());
                    buffer.writeUtf(state.mode(), 16);
                    buffer.writeBoolean(state.noAttackCooldown());
                    buffer.writeBoolean(state.attackWhileUsing());
                }
            };

    public boolean supported() {
        return version == CombatProtocol.VERSION
                && (mode.equals("26.2")
                        ? !noAttackCooldown && !attackWhileUsing
                        : mode.equals("1.8") || mode.equals("1.7"));
    }

    @Override
    public Type<CombatStatePayload> type() {
        return TYPE;
    }
}
