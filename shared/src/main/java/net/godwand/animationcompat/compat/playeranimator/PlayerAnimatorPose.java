package net.godwand.animationcompat.compat.playeranimator;

import net.godwand.animationcompat.CastClips;
import net.godwand.api.client.GodWandClientApi.CastPose;
import net.godwand.api.client.GodWandClientApi.EntityCastState;

final class PlayerAnimatorPose {
    private PlayerAnimatorPose() {}

    static CastPose select(EntityCastState state, boolean betterCombat) {
        if (CastClips.isNewDomainPose(state.pose()) || CastClips.usesNativeCrimsonPose(state)) return CastPose.NONE;
        switch (state.pose()) {
            case ICE_DOMAIN_SLASH -> { return CastPose.NONE; } // Keep the native hands aligned with the rendered sword.
            case ICE_DOMAIN_CAST, ICE_DOMAIN_DIVE, ICE_DOMAIN_AURA -> { return state.pose(); }
            default -> { }
        }
        if (!betterCombat) return CastClips.usesNativeFugaChargePose(state) ? CastPose.NONE : state.pose();
        if (state.cutsceneForLocalPlayer()) return CastPose.NONE;
        // Keep the native timing and motion for staged spells and wing flight.
        return switch (state.pose()) {
            case HOLDING_WAND, CHARGING_GENERIC -> state.pose();
            default -> CastPose.NONE;
        };
    }
}
