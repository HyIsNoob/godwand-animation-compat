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

    public static float fugaBowBlend(float age) {
        float t = Math.max(0, Math.min(1, (age - FUGA_ARROW_FORMATION_TICK) / (FUGA_BOW_STANCE_TICK - FUGA_ARROW_FORMATION_TICK)));
        return t * t * (3 - 2 * t);
    }

    public static String path(CastPose pose) {
        return pose == CastPose.NONE || isNewDomainPose(pose) ? null : pose.name().toLowerCase(Locale.ROOT);
    }

    public static boolean isIceDomain(CastPose pose) {
        return switch (pose) {
            case ICE_DOMAIN_CAST, ICE_DOMAIN_DIVE, ICE_DOMAIN_AURA, ICE_DOMAIN_SLASH -> true;
            default -> false;
        };
    }

    public static boolean usesNativeCrimsonPose(EntityCastState cast) {
        // API v4 identifies the skill while its opening and attack poses are still reported as generic wand states.
        return cast.skill() != null && cast.skill().name().equals("CRIMSON_SHRINE");
    }

    public static boolean isNewDomainPose(CastPose pose) {
        return switch (pose) {
            case CRIMSON_SHRINE_OPEN, CRIMSON_SHRINE_ATTACK, EVENT_HORIZON_OPEN -> true;
            default -> false;
        };
    }
}
