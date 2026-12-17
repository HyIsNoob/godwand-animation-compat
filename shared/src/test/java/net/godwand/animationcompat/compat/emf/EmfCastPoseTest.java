package net.godwand.animationcompat.compat.emf;

import net.godwand.api.client.GodWandClientApi.CastPose;
import net.godwand.api.client.GodWandClientApi.EntityCastState;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EmfCastPoseTest {
    @Test
    void usesTheCastModelWhileCastingOrDuringACutscene() {
        assertTrue(EmfCastPose.requiresCastModel(state(CastPose.FUGA_DRAW, true, false)));
        assertTrue(EmfCastPose.requiresCastModel(state(CastPose.BLOCK_DOMINION_FLYING, true, false)));
        assertTrue(EmfCastPose.requiresCastModel(state(CastPose.HOLDING_WAND, false, true)));
    }

    @Test
    void leavesThePackModelInControlBetweenCasts() {
        assertFalse(EmfCastPose.requiresCastModel(EntityCastState.IDLE));
        assertFalse(EmfCastPose.requiresCastModel(state(CastPose.HOLDING_WAND, false, false)));
        assertFalse(EmfCastPose.requiresCastModel(state(CastPose.BLOCK_DOMINION_IDLE, false, false)));
    }

    @Test
    void usesTheNativeModelInEveryIceDomainPhase() {
        for (CastPose pose : new CastPose[]{CastPose.ICE_DOMAIN_CAST, CastPose.ICE_DOMAIN_DIVE,
                CastPose.ICE_DOMAIN_AURA, CastPose.ICE_DOMAIN_SLASH}) {
            assertTrue(EmfCastPose.requiresCastModel(state(pose, true, false)), pose.name());
            assertTrue(EmfCastPose.requiresCastModel(state(pose, false, true)), pose.name());
        }
    }

    @Test
    void usesTheNativeModelForDomainGesturesWithCutscenesOff() {
        for (CastPose pose : new CastPose[]{CastPose.CRIMSON_SHRINE_OPEN,
                CastPose.CRIMSON_SHRINE_ATTACK, CastPose.EVENT_HORIZON_OPEN}) {
            assertTrue(EmfCastPose.requiresCastModel(state(pose, true, false)), pose.name());
        }
    }

    private static EntityCastState state(CastPose pose, boolean casting, boolean cutscene) {
        return new EntityCastState(null, pose, 0, 0f, casting, cutscene);
    }
}
