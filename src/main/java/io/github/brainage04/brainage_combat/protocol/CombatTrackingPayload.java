package io.github.brainage04.brainage_combat.protocol;

import io.netty.handler.codec.EncoderException;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record CombatTrackingPayload(
        int version,
        int entityId,
        int kind,
        int x,
        int y,
        int z,
        byte yaw,
        byte pitch,
        boolean onGround)
        implements CustomPacketPayload {
    public static final int INITIAL = 0;
    public static final int POSITION = 1;
    public static final int ROTATION = 2;
    public static final int POSITION_ROTATION = 3;
    public static final int TELEPORT = 4;
    public static final int HEAD = 5;
    public static final int VELOCITY = 6;
    public static final Type<CombatTrackingPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("skyport_minigames", "combat_tracking"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CombatTrackingPayload> CODEC =
            StreamCodec.of(CombatTrackingPayload::encode, CombatTrackingPayload::decode);

    public boolean valid() {
        return this.version == CombatProtocol.VERSION && this.fitsWire();
    }

    private boolean fitsWire() {
        return switch (this.kind) {
            case INITIAL, TELEPORT, ROTATION, HEAD -> true;
            case POSITION, POSITION_ROTATION ->
                    fitsByte(this.x) && fitsByte(this.y) && fitsByte(this.z);
            case VELOCITY -> fitsShort(this.x) && fitsShort(this.y) && fitsShort(this.z);
            default -> false;
        };
    }

    private static boolean fitsByte(final int value) {
        return value >= Byte.MIN_VALUE && value <= Byte.MAX_VALUE;
    }

    private static boolean fitsShort(final int value) {
        return value >= Short.MIN_VALUE && value <= Short.MAX_VALUE;
    }

    private static CombatTrackingPayload decode(final RegistryFriendlyByteBuf buffer) {
        final int version = buffer.readVarInt();
        final int entityId = buffer.readVarInt();
        final int kind = buffer.readUnsignedByte();
        int x = 0;
        int y = 0;
        int z = 0;
        switch (kind) {
            case INITIAL, TELEPORT -> {
                x = buffer.readInt();
                y = buffer.readInt();
                z = buffer.readInt();
            }
            case POSITION, POSITION_ROTATION -> {
                x = buffer.readByte();
                y = buffer.readByte();
                z = buffer.readByte();
            }
            case VELOCITY -> {
                x = buffer.readShort();
                y = buffer.readShort();
                z = buffer.readShort();
            }
            case ROTATION, HEAD -> {}
            default ->
                    throw new IllegalArgumentException("Unknown legacy tracking update: " + kind);
        }
        final byte yaw = kind == VELOCITY ? 0 : buffer.readByte();
        final byte pitch = kind == VELOCITY || kind == HEAD ? 0 : buffer.readByte();
        final boolean onGround = kind != VELOCITY && kind != HEAD && buffer.readBoolean();
        return new CombatTrackingPayload(version, entityId, kind, x, y, z, yaw, pitch, onGround);
    }

    private static void encode(
            final RegistryFriendlyByteBuf buffer, final CombatTrackingPayload payload) {
        if (!payload.fitsWire()) {
            throw new EncoderException("Unrepresentable legacy tracking update: " + payload);
        }
        buffer.writeVarInt(payload.version());
        buffer.writeVarInt(payload.entityId());
        buffer.writeByte(payload.kind());
        switch (payload.kind()) {
            case INITIAL, TELEPORT -> {
                buffer.writeInt(payload.x());
                buffer.writeInt(payload.y());
                buffer.writeInt(payload.z());
            }
            case POSITION, POSITION_ROTATION -> {
                buffer.writeByte(payload.x());
                buffer.writeByte(payload.y());
                buffer.writeByte(payload.z());
            }
            case VELOCITY -> {
                buffer.writeShort(payload.x());
                buffer.writeShort(payload.y());
                buffer.writeShort(payload.z());
            }
            case ROTATION, HEAD -> {}
        }
        if (payload.kind() == VELOCITY) {
            return;
        }
        buffer.writeByte(payload.yaw());
        if (payload.kind() != HEAD) {
            buffer.writeByte(payload.pitch());
            buffer.writeBoolean(payload.onGround());
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
