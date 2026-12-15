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

    private static YsmIceDomainPose.Arms fallback(CastPose pose, float age) {
        return YsmIceDomainPose.fallback(new EntityCastState(null, pose, 0, age, true, false));
    }

    private static int pose(CastPose pose, float age) {
        return YsmCastPose.molang(new EntityCastState(null, pose, 0, age, true, false));
    }
}
