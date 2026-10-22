package io.github.brainage04.brainage_combat.protocol;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Historical remote-player update semantics, separate from the player's own motion channel. */
public record CombatTrackingPayload(
        int version,
        int entityId,
        int mode,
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
            new Type<>(Identifier.fromNamespaceAndPath("brainage_minigames", "combat_tracking"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CombatTrackingPayload> CODEC =
            StreamCodec.of(CombatTrackingPayload::encode, CombatTrackingPayload::decode);

    public boolean valid() {
        return version == CombatProtocol.VERSION
                && (mode == 1 || mode == 2)
                && kind >= INITIAL
                && kind <= VELOCITY;
    }

    private static CombatTrackingPayload decode(RegistryFriendlyByteBuf buffer) {
        int version = buffer.readVarInt();
        int entityId = buffer.readVarInt();
        int mode = buffer.readUnsignedByte();
        int kind = buffer.readUnsignedByte();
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
        byte yaw = kind == VELOCITY ? 0 : buffer.readByte();
        byte pitch = kind == VELOCITY || kind == HEAD ? 0 : buffer.readByte();
        boolean onGround = kind != VELOCITY && kind != HEAD && buffer.readBoolean();
        return new CombatTrackingPayload(
                version, entityId, mode, kind, x, y, z, yaw, pitch, onGround);
    }

    private static void encode(RegistryFriendlyByteBuf buffer, CombatTrackingPayload payload) {
        buffer.writeVarInt(payload.version());
        buffer.writeVarInt(payload.entityId());
        buffer.writeByte(payload.mode());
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
            default ->
                    throw new IllegalArgumentException(
                            "Unknown legacy tracking update: " + payload.kind());
        }
        if (payload.kind() != VELOCITY) {
            buffer.writeByte(payload.yaw());
            if (payload.kind() != HEAD) buffer.writeByte(payload.pitch());
            if (payload.kind() != HEAD) buffer.writeBoolean(payload.onGround());
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
