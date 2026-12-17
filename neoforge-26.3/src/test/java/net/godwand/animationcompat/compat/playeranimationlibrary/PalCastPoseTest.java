package net.godwand.animationcompat.compat.playeranimationlibrary;

import net.godwand.api.GodWandSkill;
import net.godwand.api.client.GodWandClientApi.CastPose;
import net.godwand.api.client.GodWandClientApi.EntityCastState;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PalCastPoseTest {
    @Test
    void keepsCrimsonShrineNativeWhileTheApiOnlyReportsAnEquippedWand() {
        for (var pose : EnumSet.of(CastPose.HOLDING_WAND, CastPose.CHARGING_GENERIC)) {
            var crimson = new EntityCastState(GodWandSkill.CRIMSON_SHRINE, pose, 0, 0f, false, false);
            assertEquals(CastPose.NONE, PalCastPose.select(crimson));
        }
    }

    @Test
    void nativeCastAndWingPosesStayInControlEvenOutsideCutscenes() {
        var nativePoses = EnumSet.complementOf(EnumSet.of(CastPose.NONE, CastPose.HOLDING_WAND, CastPose.CHARGING_GENERIC,
                CastPose.ICE_DOMAIN_CAST, CastPose.ICE_DOMAIN_DIVE, CastPose.ICE_DOMAIN_AURA));
        for (var pose : nativePoses) {
            assertEquals(CastPose.NONE, PalCastPose.select(state(pose, false)), pose.name());
        }
    }

    @Test
    void playsIceDomainClipsWhileLeavingTheSlashToGodWand() {
        for (var pose : EnumSet.of(CastPose.ICE_DOMAIN_CAST, CastPose.ICE_DOMAIN_DIVE, CastPose.ICE_DOMAIN_AURA)) {
            assertEquals(pose, PalCastPose.select(state(pose, true)));
        }
        assertEquals(CastPose.NONE, PalCastPose.select(state(CastPose.ICE_DOMAIN_SLASH, true)));
    }

    @Test
    void passiveAndGenericPosesYieldWhileGodWandOwnsTheScene() {
        for (var pose : EnumSet.of(CastPose.HOLDING_WAND, CastPose.CHARGING_GENERIC)) {
            assertEquals(pose, PalCastPose.select(state(pose, false)));
            assertEquals(CastPose.NONE, PalCastPose.select(state(pose, true)));
        }
        assertEquals(CastPose.NONE, PalCastPose.select(EntityCastState.IDLE));
    }

    private static EntityCastState state(CastPose pose, boolean cutscene) {
        return new EntityCastState(null, pose, 0, 192f, true, cutscene);
    }
}
