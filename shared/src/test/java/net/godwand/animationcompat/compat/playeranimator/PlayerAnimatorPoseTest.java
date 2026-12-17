package net.godwand.animationcompat.compat.playeranimator;

import net.godwand.api.GodWandSkill;
import net.godwand.api.client.GodWandClientApi.CastPose;
import net.godwand.api.client.GodWandClientApi.EntityCastState;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PlayerAnimatorPoseTest {
    @Test
    void keepsCrimsonShrineNativeWhileTheApiOnlyReportsAnEquippedWand() {
        for (var pose : EnumSet.of(CastPose.HOLDING_WAND, CastPose.CHARGING_GENERIC)) {
            var crimson = new EntityCastState(GodWandSkill.CRIMSON_SHRINE, pose, 0, 0f, false, false);
            assertEquals(CastPose.NONE, PlayerAnimatorPose.select(crimson, false));
            assertEquals(CastPose.NONE, PlayerAnimatorPose.select(crimson, true));
        }
    }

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

    @Test
    void leavesEventHorizonAndAllCrimsonAttacksToGodWand() {
        var horizon = new EntityCastState(GodWandSkill.PURPLE, CastPose.EVENT_HORIZON_OPEN, 1, 24f, true, false);
        assertEquals(CastPose.NONE, PlayerAnimatorPose.select(horizon, false));
        for (int phase = 0; phase < 4; phase++) {
            var attack = new EntityCastState(GodWandSkill.CRIMSON_SHRINE, CastPose.CRIMSON_SHRINE_ATTACK, phase, 4f, true, false);
            assertEquals(CastPose.NONE, PlayerAnimatorPose.select(attack, false));
            assertEquals(CastPose.NONE, PlayerAnimatorPose.select(attack, true));
        }
        var purple = new EntityCastState(GodWandSkill.PURPLE, CastPose.PURPLE_SHOT, 2, 24f, true, false);
        assertEquals(CastPose.PURPLE_SHOT, PlayerAnimatorPose.select(purple, false));
    }

    private static EntityCastState state(CastPose pose, float ageTicks, boolean cutscene) {
        return new EntityCastState(null, pose, 0, ageTicks, true, cutscene);
    }
}
