package net.godwand.animationcompat.compat.playeranimationlibrary;

import net.godwand.animationcompat.CastClips;
import net.godwand.api.client.GodWandClientApi.CastPose;
import net.godwand.api.client.GodWandClientApi.EntityCastState;

final class PalCastPose {
    private PalCastPose() {}

    static CastPose select(EntityCastState state) {
        if (CastClips.isNewDomainPose(state.pose()) || CastClips.usesNativeCrimsonPose(state)) return CastPose.NONE;
        switch (state.pose()) {
            case ICE_DOMAIN_CAST, ICE_DOMAIN_DIVE, ICE_DOMAIN_AURA -> { return state.pose(); }
            default -> { }
        }
        if (state.cutsceneForLocalPlayer()) return CastPose.NONE;
        // God Wand's special casts and wing flight calculate poses from the current scene and flight state.
        return switch (state.pose()) {
            case HOLDING_WAND, CHARGING_GENERIC -> state.pose();
            default -> CastPose.NONE;
        };
    }
}
