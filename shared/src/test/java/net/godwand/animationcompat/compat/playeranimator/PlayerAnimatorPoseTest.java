package net.godwand.animationcompat.compat.playeranimator;

import net.godwand.api.client.GodWandClientApi.CastPose;
import net.godwand.api.client.GodWandClientApi.EntityCastState;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PlayerAnimatorPoseTest {
    @Test
    void betterCombatKeepsNativeStagedCastsAndFlightWithOrWithoutCutscenes() {
        var nativePoses = EnumSet.complementOf(EnumSet.of(CastPose.HOLDING_WAND, CastPose.CHARGING_GENERIC,
                CastPose.ICE_DOMAIN_CAST, CastPose.ICE_DOMAIN_DIVE, CastPose.ICE_DOMAIN_AURA));
        for (var pose : nativePoses) {
            assertEquals(CastPose.NONE, PlayerAnimatorPose.select(state(pose, 195f, false), true), pose.name());
            assertEquals(CastPose.NONE, PlayerAnimatorPose.select(state(pose, 195f, true), true), pose.name());
        }
    }

    @Test
    void playsIceDomainClipsButLeavesIceSlashAlignedWithTheNativeSword() {
        for (boolean betterCombat : new boolean[]{false, true}) {
            for (var pose : EnumSet.of(CastPose.ICE_DOMAIN_CAST, CastPose.ICE_DOMAIN_DIVE, CastPose.ICE_DOMAIN_AURA)) {
                assertEquals(pose, PlayerAnimatorPose.select(state(pose, 18f, true), betterCombat));
            }
            assertEquals(CastPose.NONE, PlayerAnimatorPose.select(state(CastPose.ICE_DOMAIN_SLASH, 22f, true), betterCombat));
        }
    }

    @Test
    void betterCombatUsesHoldAndGenericClipsOnlyOutsideCutscenes() {
        for (var pose : EnumSet.of(CastPose.HOLDING_WAND, CastPose.CHARGING_GENERIC)) {
            assertEquals(pose, PlayerAnimatorPose.select(state(pose, 10f, false), true));
            assertEquals(CastPose.NONE, PlayerAnimatorPose.select(state(pose, 10f, true), true));
        }
    }

    @Test
    void standaloneAnimatorKeepsItsClipsAndNativeFugaWindUp() {
        assertEquals(CastPose.NONE, PlayerAnimatorPose.select(state(CastPose.FUGA_DRAW, 189f, true), false));
        assertEquals(CastPose.FUGA_DRAW, PlayerAnimatorPose.select(state(CastPose.FUGA_DRAW, 190f, true), false));
        assertEquals(CastPose.ATOMIC_RELEASE, PlayerAnimatorPose.select(state(CastPose.ATOMIC_RELEASE, 410f, true), false));
        assertEquals(CastPose.BLOCK_DOMINION_FLYING, PlayerAnimatorPose.select(state(CastPose.BLOCK_DOMINION_FLYING, 0f, false), false));
    }

    private static EntityCastState state(CastPose pose, float ageTicks, boolean cutscene) {
        return new EntityCastState(null, pose, 0, ageTicks, true, cutscene);
    }
}
