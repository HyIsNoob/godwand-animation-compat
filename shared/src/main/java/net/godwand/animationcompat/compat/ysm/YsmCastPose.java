package net.godwand.animationcompat.compat.ysm;

import net.godwand.animationcompat.CastClips;
import net.godwand.api.client.GodWandClientApi.CastPose;
import net.godwand.api.client.GodWandClientApi.EntityCastState;

final class YsmCastPose {
    private static final int FUGA_RITUAL_MOLANG = 17;
    static final int DOMAIN_PHASE_COUNT = 4;

    private YsmCastPose() {}

    static int slotCount() {
        return Math.max(CastPose.values().length + 1, FUGA_RITUAL_MOLANG + 1);
    }

    static int molang(EntityCastState cast) {
        if (CastClips.isFugaRitual(cast)) return FUGA_RITUAL_MOLANG;
        int ordinal = cast.pose().ordinal();
        // Slot 17 predates the domain poses, so the appended API ordinals are shifted by one.
        return ordinal < FUGA_RITUAL_MOLANG ? ordinal : ordinal + 1;
    }

    static int phase(EntityCastState cast) {
        int phaseCount = switch (cast.pose()) {
            case CRIMSON_SHRINE_ATTACK -> DOMAIN_PHASE_COUNT;
            case CRIMSON_SHRINE_OPEN, EVENT_HORIZON_OPEN -> 3;
            default -> 0;
        };
        return cast.phase() >= 0 && cast.phase() < phaseCount ? cast.phase() : 0;
    }
}
