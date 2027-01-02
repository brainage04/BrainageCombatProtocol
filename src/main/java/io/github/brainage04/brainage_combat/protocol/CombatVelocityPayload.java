package io.github.brainage04.brainage_combat.protocol;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

public record CombatVelocityPayload(int version, int entityId, short x, short y, short z)
        implements CustomPacketPayload {
    private static final double MAX_MOTION = 3.9;
    private static final double MOTION_PACKET_SCALE = 8000.0;

    public static final Type<CombatVelocityPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("skyport_minigames", "combat_velocity"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CombatVelocityPayload> CODEC =
            StreamCodec.of(CombatVelocityPayload::encode, CombatVelocityPayload::decode);

    public boolean supported() {
        return this.version == CombatProtocol.VERSION;
    }

    public static CombatVelocityPayload fromMovement(final int entityId, final Vec3 movement) {
        return new CombatVelocityPayload(
                CombatProtocol.VERSION,
                entityId,
                quantize(movement.x),
                quantize(movement.y),
                quantize(movement.z));
    }

    private static short quantize(final double value) {
        return (short) (Math.clamp(value, -MAX_MOTION, MAX_MOTION) * MOTION_PACKET_SCALE);
    }

    private static CombatVelocityPayload decode(final RegistryFriendlyByteBuf buffer) {
        return new CombatVelocityPayload(
                buffer.readVarInt(),
                buffer.readVarInt(),
                buffer.readShort(),
                buffer.readShort(),
                buffer.readShort());
    }

    private static void encode(
            final RegistryFriendlyByteBuf buffer, final CombatVelocityPayload payload) {
        buffer.writeVarInt(payload.version());
        buffer.writeVarInt(payload.entityId());
        buffer.writeShort(payload.x());
        buffer.writeShort(payload.y());
        buffer.writeShort(payload.z());
    }

    public Vec3 movement() {
        return new Vec3(
                this.x / MOTION_PACKET_SCALE,
                this.y / MOTION_PACKET_SCALE,
                this.z / MOTION_PACKET_SCALE);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
