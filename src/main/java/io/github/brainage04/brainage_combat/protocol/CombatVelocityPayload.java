package io.github.brainage04.brainage_combat.protocol;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

/** Historical signed-short motion without the native connection's lossy LP-vector codec. */
public record CombatVelocityPayload(int version, int entityId, short x, short y, short z)
        implements CustomPacketPayload {
    public static final Type<CombatVelocityPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("brainage_minigames", "combat_velocity"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CombatVelocityPayload> CODEC =
            StreamCodec.of(CombatVelocityPayload::encode, CombatVelocityPayload::decode);

    public static CombatVelocityPayload fromMovement(int entityId, Vec3 movement) {
        return new CombatVelocityPayload(
                CombatProtocol.VERSION,
                entityId,
                quantize(movement.x),
                quantize(movement.y),
                quantize(movement.z));
    }

    private static short quantize(double value) {
        return (short) (Math.clamp(value, -3.9, 3.9) * 8000.0);
    }

    private static CombatVelocityPayload decode(RegistryFriendlyByteBuf buffer) {
        return new CombatVelocityPayload(
                buffer.readVarInt(),
                buffer.readVarInt(),
                buffer.readShort(),
                buffer.readShort(),
                buffer.readShort());
    }

    private static void encode(RegistryFriendlyByteBuf buffer, CombatVelocityPayload payload) {
        buffer.writeVarInt(payload.version());
        buffer.writeVarInt(payload.entityId());
        buffer.writeShort(payload.x());
        buffer.writeShort(payload.y());
        buffer.writeShort(payload.z());
    }

    public Vec3 movement() {
        return new Vec3(x / 8000.0, y / 8000.0, z / 8000.0);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
