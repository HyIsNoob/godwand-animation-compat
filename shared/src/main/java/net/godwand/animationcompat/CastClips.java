package net.godwand.animationcompat;

import net.godwand.api.client.GodWandClientApi.CastPose;
import net.godwand.api.client.GodWandClientApi.EntityCastState;

import java.util.Locale;

public final class CastClips {
    // God Wand 1.8.1 blends the Fuga arms into the bow stance over charge ticks 144–190.
    private static final float FUGA_ARROW_FORMATION_TICK = 144f;
    private static final float FUGA_BOW_STANCE_TICK = 190f;

    private CastClips() {}

    public static boolean isFugaRitual(EntityCastState cast) {
        return cast.pose() == CastPose.FUGA_DRAW && cast.ageTicks() <= FUGA_ARROW_FORMATION_TICK;
    }

    public static boolean usesNativeFugaChargePose(EntityCastState cast) {
        return cast.pose() == CastPose.FUGA_DRAW && cast.ageTicks() < FUGA_BOW_STANCE_TICK;
    }

    public static String path(CastPose pose) {
        return pose == CastPose.NONE ? null : pose.name().toLowerCase(Locale.ROOT);
    }
}
