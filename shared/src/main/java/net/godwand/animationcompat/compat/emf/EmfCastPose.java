package net.godwand.animationcompat.compat.emf;

import net.godwand.api.client.GodWandClientApi.EntityCastState;

final class EmfCastPose {
    private EmfCastPose() {}

    static boolean requiresCastModel(EntityCastState cast) {
        return cast.casting() || cast.cutsceneForLocalPlayer();
    }
}
