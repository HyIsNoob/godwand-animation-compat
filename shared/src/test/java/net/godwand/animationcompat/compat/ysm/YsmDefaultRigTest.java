package net.godwand.animationcompat.compat.ysm;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class YsmDefaultRigTest {
    @Test
    void customModelMayAddDecorativeBonesToTheDefaultRig() {
        var joints = new HashMap<>(YsmDefaultRig.JOINTS);
        joints.put("Hat", new YsmDefaultRig.Joint(0, 40, 0, 0, 0, 0));

        assertTrue(YsmDefaultRig.matches(joints));
    }

    @Test
    void modelWithMissingForearmDoesNotUseTheDefaultPoses() {
        var joints = new HashMap<>(YsmDefaultRig.JOINTS);
        joints.remove("LeftForeArm");

        assertFalse(YsmDefaultRig.matches(joints));
    }

    @Test
    void modelWithTheSameJointNamesButADifferentHandPositionDoesNotMatch() {
        var joints = new HashMap<>(YsmDefaultRig.JOINTS);
        var hand = joints.get("RightHandLocator");
        joints.put("RightHandLocator", new YsmDefaultRig.Joint(hand.x(), hand.y() + 1, hand.z(),
                hand.pitch(), hand.yaw(), hand.roll()));

        assertFalse(YsmDefaultRig.matches(joints));
    }

    @Test
    void modelWithADifferentArmRestRotationDoesNotMatch() {
        var joints = new HashMap<>(YsmDefaultRig.JOINTS);
        var arm = joints.get("LeftArm");
        joints.put("LeftArm", new YsmDefaultRig.Joint(arm.x(), arm.y(), arm.z(),
                arm.pitch(), arm.yaw(), arm.roll() + .2f));

        assertFalse(YsmDefaultRig.matches(joints));
    }

    @Test
    void detectsAReparentedHandEvenWhenItsJointAndPivotHaveNotChanged() {
        var ids = new HashMap<String, Integer>();
        YsmDefaultRig.JOINTS.keySet().forEach(name -> ids.put(name, ids.size()));
        var left = List.of("Root", "MAllBody", "AllBody", "UpBody", "UpperBody",
                "Arm", "LeftArm", "LeftForeArm", "LeftHand", "LeftHandLocator").stream().map(ids::get).toList();
        var right = List.of("Root", "MAllBody", "AllBody", "UpBody", "UpperBody",
                "Arm", "RightArm", "RightForeArm", "RightHand", "RightHandLocator").stream().map(ids::get).toList();
        var head = List.of("Root", "MAllBody", "AllBody", "UpBody", "UpperBody",
                "AllHead", "MHead", "Head").stream().map(ids::get).toList();

        assertTrue(YsmDefaultRig.matchesAnchorPaths(ids, left, right, head));
        var different = new ArrayList<>(left);
        different.set(7, ids.get("RightForeArm"));
        assertFalse(YsmDefaultRig.matchesAnchorPaths(ids, different, right, head));
    }
}
