package io.github.brainage04.brainage_combat.protocol;

import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.EntityAttachments;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.phys.Vec3;

public enum LegacyPlayerShape {
    ;

    private static final float PLAYER_WIDTH = 0.6F;
    private static final float PLAYER_HEIGHT = 1.8F;
    private static final float CROUCHING_EYE_HEIGHT = 1.54F;

    public static final EntityDimensions CROUCHING =
            EntityDimensions.scalable(PLAYER_WIDTH, PLAYER_HEIGHT)
                    .withEyeHeight(CROUCHING_EYE_HEIGHT)
                    .withAttachments(
                            EntityAttachments.builder()
                                    .attach(EntityAttachment.VEHICLE, new Vec3(0, 0.6, 0)));

    public static final EntityDimensions SWIMMING =
            EntityDimensions.scalable(PLAYER_WIDTH, PLAYER_HEIGHT)
                    .withEyeHeight(Avatar.DEFAULT_EYE_HEIGHT)
                    .withAttachments(
                            EntityAttachments.builder()
                                    .attach(EntityAttachment.VEHICLE, new Vec3(0, 0.6, 0)));
}
