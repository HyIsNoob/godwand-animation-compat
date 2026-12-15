package net.godwand.animationcompat.compat.ysm;

import net.godwand.animationcompat.CastClips;
import net.godwand.api.client.GodWandClientApi.CastPose;
import net.godwand.api.client.GodWandClientApi.EntityCastState;

final class YsmCastPose {
    private static final int FUGA_RITUAL_MOLANG = 17;

    private YsmCastPose() {}

    static int slotCount() {
        return Math.max(CastPose.values().length + 1, FUGA_RITUAL_MOLANG + 1);
    }

    static int molang(EntityCastState cast) {
        if (CastClips.isFugaRitual(cast)) return FUGA_RITUAL_MOLANG;
        int ordinal = cast.pose().ordinal();
        // Slot 17 predates the Ice Domain poses, so API ordinals 17–20 map to 18–21.
        return ordinal < FUGA_RITUAL_MOLANG ? ordinal : ordinal + 1;
    }
}
