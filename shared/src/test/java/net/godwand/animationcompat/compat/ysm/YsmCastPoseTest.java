package net.godwand.animationcompat.compat.ysm;

import net.godwand.api.client.GodWandClientApi.CastPose;
import net.godwand.api.client.GodWandClientApi.EntityCastState;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class YsmCastPoseTest {
    @Test
    void reservesFugaRitualAndMapsTheNewIcePosesWithinTheAllocatedSlots() {
        assertEquals(17, pose(CastPose.FUGA_DRAW, 144));
        assertEquals(5, pose(CastPose.FUGA_DRAW, 145));
        assertEquals(18, pose(CastPose.ICE_DOMAIN_CAST, 0));
        assertEquals(19, pose(CastPose.ICE_DOMAIN_DIVE, 0));
        assertEquals(20, pose(CastPose.ICE_DOMAIN_AURA, 0));
        assertEquals(21, pose(CastPose.ICE_DOMAIN_SLASH, 0));
        assertEquals(22, pose(CastPose.CRIMSON_SHRINE_OPEN, 0));
        assertEquals(23, pose(CastPose.CRIMSON_SHRINE_ATTACK, 0));
        assertEquals(24, pose(CastPose.EVENT_HORIZON_OPEN, 0));
        assertEquals(CastPose.values().length + 1, YsmCastPose.slotCount());
        for (CastPose cast : CastPose.values()) {
            int current = pose(cast, 0);
            assertTrue(current >= 0 && current < YsmCastPose.slotCount(), cast.name());
        }
    }

    @Test
    void fallbackArmMotionFollowsIceTimingAndKeepsTheAuthoredSlash() {
        assertEquals(0f, fallback(CastPose.ICE_DOMAIN_CAST, 0).mainPitch(), 0.001f);
        assertTrue(fallback(CastPose.ICE_DOMAIN_CAST, 10).mainPitch() < -90);
        assertEquals(0f, fallback(CastPose.ICE_DOMAIN_CAST, 42).mainPitch(), 0.001f);
        assertTrue(fallback(CastPose.ICE_DOMAIN_DIVE, 24).mainPitch()
                < fallback(CastPose.ICE_DOMAIN_DIVE, 52).mainPitch());
        assertEquals(0f, fallback(CastPose.ICE_DOMAIN_DIVE, 74).mainPitch(), 0.001f);
        assertTrue(fallback(CastPose.ICE_DOMAIN_AURA, 10).offPitch() < -60);
        assertTrue(fallback(CastPose.ICE_DOMAIN_AURA, 80).offPitch() < -60);
        assertNull(fallback(CastPose.ICE_DOMAIN_SLASH, 22));
    }

    @Test
    void publishesDomainPhasesAndResetsThemWhenTheCastEnds() {
        for (CastPose opening : new CastPose[]{CastPose.CRIMSON_SHRINE_OPEN, CastPose.EVENT_HORIZON_OPEN}) {
            for (int phase = 0; phase < 3; phase++) {
                assertEquals(phase, YsmCastPose.phase(new EntityCastState(null, opening, phase, 0f, true, false)));
            }
            assertEquals(0, YsmCastPose.phase(new EntityCastState(null, opening, 3, 0f, true, false)));
        }
        for (int phase = 0; phase < 4; phase++) {
            var attack = new EntityCastState(null, CastPose.CRIMSON_SHRINE_ATTACK, phase, 0f, true, false);
            assertEquals(phase, YsmCastPose.phase(attack));
        }
        assertEquals(0, YsmCastPose.phase(EntityCastState.IDLE));
    }

    private static YsmIceDomainPose.Arms fallback(CastPose pose, float age) {
        return YsmIceDomainPose.fallback(new EntityCastState(null, pose, 0, age, true, false));
    }

    private static int pose(CastPose pose, float age) {
        return YsmCastPose.molang(new EntityCastState(null, pose, 0, age, true, false));
    }
}
