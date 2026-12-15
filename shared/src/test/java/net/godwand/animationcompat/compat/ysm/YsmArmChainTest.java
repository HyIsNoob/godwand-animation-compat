package net.godwand.animationcompat.compat.ysm;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class YsmArmChainTest {
    private static final Map<Integer, YsmArmChain.Bone> BONES = Map.of(
            1, new YsmArmChain.Bone("CustomRoot", 10),
            2, new YsmArmChain.Bone("AccessoryParent", 4),
            3, new YsmArmChain.Bone("LeftArm", 17),
            4, new YsmArmChain.Bone("LeftForeArm", 8),
            5, new YsmArmChain.Bone("LeftHand7", 2),
            6, new YsmArmChain.Bone("LeftHandLocator", 13),
            7, new YsmArmChain.Bone("RightHand", 5),
            8, new YsmArmChain.Bone("LeftHand", 20),
            9, new YsmArmChain.Bone("finger_left_5", 21));

    @Test
    void followsTheHandAnchorThroughCustomParentsAndANumberedHand() {
        var arm = YsmArmChain.find("Left", List.of(1, 2, 3, 4, 5, 6), BONES);
        assertNotNull(arm);
        assertArrayEquals(new int[]{10, 4}, arm.parents());
        assertEquals(17, arm.upper());
        assertEquals(8, arm.forearm());
        assertEquals(2, arm.hand());
    }

    @Test
    void refusesIncompleteCrossedOrCyclicHandPaths() {
        assertNull(YsmArmChain.find("Left", List.of(1, 3, 5, 6), BONES));
        assertNull(YsmArmChain.find("Left", List.of(1, 3, 4, 7, 6), BONES));
        assertNull(YsmArmChain.find("Left", List.of(1, 3, 3, 4, 5, 6), BONES));
        assertNull(YsmArmChain.find("Left", List.of(1, 3, 4, 8, 7, 6), BONES));
        assertNull(YsmArmChain.find("Left", List.of(1, 3, 4, 9, 6), BONES));
    }

    @Test
    void recognizesALocatorAttachedDirectlyToTheForearm() {
        var arm = YsmArmChain.find("Left", List.of(1, 3, 4, 6), BONES);
        assertNotNull(arm);
        assertEquals(-1, arm.hand());
        assertArrayEquals(new int[]{17, 8}, YsmArmChain.writable(arm, null));
    }

    @Test
    void leavesFingerBonesAndTheLocatorOutOfTheWritableSlots() {
        var arm = YsmArmChain.find("Left", List.of(1, 3, 4, 8, 5, 9, 6), BONES);
        assertNotNull(arm);
        assertEquals(20, arm.hand());
        assertArrayEquals(new int[]{17, 8, 20}, YsmArmChain.writable(null, arm));
    }
}
