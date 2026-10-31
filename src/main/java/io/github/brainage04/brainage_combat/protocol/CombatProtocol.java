package io.github.brainage04.brainage_combat.protocol;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

/** Loaded once by Fabric even when both BM and the companion nest this protocol mod. */
public final class CombatProtocol implements ModInitializer {
    public static final int VERSION = 1;

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.clientboundPlay()
                .register(CombatStatePayload.TYPE, CombatStatePayload.CODEC);
        PayloadTypeRegistry.clientboundPlay()
                .register(CombatVelocityPayload.TYPE, CombatVelocityPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay()
                .register(CombatShapePayload.TYPE, CombatShapePayload.CODEC);
        PayloadTypeRegistry.clientboundPlay()
                .register(CombatTrackingPayload.TYPE, CombatTrackingPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay()
                .register(BoatDropSpeedPayload.TYPE, BoatDropSpeedPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay()
                .register(CombatSwimPayload.TYPE, CombatSwimPayload.CODEC);
    }
}
