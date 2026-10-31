package io.github.brainage04.brainage_combat.protocol;

import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.EntityAttachments;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.phys.Vec3;

/** Agreed physical shape, shared by the server and companion; other poses remain native. */
public final class LegacyPlayerShape {
    public static final EntityDimensions CROUCHING =
            EntityDimensions.scalable(0.6F, 1.8F)
                    .withEyeHeight(1.54F)
                    .withAttachments(
                            EntityAttachments.builder()
                                    .attach(EntityAttachment.VEHICLE, new Vec3(0, 0.6, 0)));

    /**
     * 1.7 and 1.8 have no swim pose: the key {@code Pose.SWIMMING} keeps the standing box and eye
     * height. With the standing box under that key the crawl fallback of {@code
     * Player.updatePlayerPose} can never fire either.
     */
    public static final EntityDimensions SWIMMING =
            EntityDimensions.scalable(0.6F, 1.8F)
                    .withEyeHeight(1.62F)
                    .withAttachments(
                            EntityAttachments.builder()
                                    .attach(EntityAttachment.VEHICLE, new Vec3(0, 0.6, 0)));

    private LegacyPlayerShape() {}
}
