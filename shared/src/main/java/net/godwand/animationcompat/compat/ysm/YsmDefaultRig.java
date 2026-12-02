package net.godwand.animationcompat.compat.ysm;

import java.util.List;
import java.util.Map;

final class YsmDefaultRig {
    private static final float EPSILON = .0001f;
    private static final float ARM_ROLL = (float) Math.toRadians(18);

    // Bind pose of the joints read or written by the retargeter, plus the held-item anchors.
    // Based on the CC0 Default model included with YSM 2.6.5. Cosmetic bones do not affect the match.
    static final Map<String, Joint> JOINTS = Map.ofEntries(
            joint("Root", 0, 0, 0),
            joint("MAllBody", 0, 20.65f, 0),
            joint("AllBody", 0, 20.65f, 0),
            joint("UpBody", 0, 20.65f, 0),
            joint("UpperBody", 0, 20.65f, 0),
            joint("AllHead", 0, 32.425f, -.025f),
            joint("MHead", 0, 33.05f, 0),
            joint("Head", 0, 33.05f, 0),
            joint("Arm", .2f, 31.275f, 0),
            Map.entry("LeftArm", new Joint(-3.4f, 31.025f, 0, 0, 0, -ARM_ROLL)),
            joint("LeftForeArm", -4.125f, 25.075f, .025f),
            joint("LeftHand", -4.125f, 19.575f, .025f),
            joint("LeftHandLocator", -4.125f, 19.575f, .025f),
            Map.entry("RightArm", new Joint(3.4f, 31.025f, 0, 0, 0, ARM_ROLL)),
            joint("RightForeArm", 4.125f, 25.075f, .025f),
            joint("RightHand", 4.125f, 19.575f, .025f),
            joint("RightHandLocator", 4.125f, 19.575f, .025f),
            joint("DownBody", 0, 20.65f, 0),
            joint("Leg", 0, 21.15f, 0),
            joint("LeftLeg", -2.4f, 21.15f, 0),
            joint("LeftLowerLeg", -2.2f, 11.7f, 0),
            joint("LeftFoot", -2.1875f, 2.5f, .1375f),
            joint("RightLeg", 2.4f, 21.15f, 0),
            joint("RightLowerLeg", 2.2f, 11.7f, 0),
            joint("RightFoot", 2.1875f, 2.5f, -.1375f));

    private static final List<String> LEFT_HAND = List.of("Root", "MAllBody", "AllBody", "UpBody", "UpperBody",
            "Arm", "LeftArm", "LeftForeArm", "LeftHand", "LeftHandLocator");
    private static final List<String> RIGHT_HAND = List.of("Root", "MAllBody", "AllBody", "UpBody", "UpperBody",
            "Arm", "RightArm", "RightForeArm", "RightHand", "RightHandLocator");
    private static final List<String> HEAD = List.of("Root", "MAllBody", "AllBody", "UpBody", "UpperBody",
            "AllHead", "MHead", "Head");

    private YsmDefaultRig() {}

    static boolean matches(Map<String, Joint> joints) {
        for (var expected : JOINTS.entrySet()) {
            if (!expected.getValue().matches(joints.get(expected.getKey()))) return false;
        }
        return true;
    }

    static boolean matchesAnchorPaths(Map<String, Integer> ids, List<?> leftHand, List<?> rightHand, List<?> head) {
        return matchesPath(ids, leftHand, LEFT_HAND) && matchesPath(ids, rightHand, RIGHT_HAND)
                && matchesPath(ids, head, HEAD);
    }

    private static boolean matchesPath(Map<String, Integer> ids, List<?> actual, List<String> expected) {
        if (actual == null || actual.size() != expected.size()) return false;
        for (int i = 0; i < expected.size(); i++) {
            Integer id = ids.get(expected.get(i));
            if (id == null || !id.equals(actual.get(i))) return false;
        }
        return true;
    }

    private static Map.Entry<String, Joint> joint(String name, float x, float y, float z) {
        return Map.entry(name, new Joint(x, y, z, 0, 0, 0));
    }

    record Joint(float x, float y, float z, float pitch, float yaw, float roll) {
        boolean matches(Joint joint) {
            return joint != null && close(x, joint.x) && close(y, joint.y) && close(z, joint.z)
                    && close(pitch, joint.pitch) && close(yaw, joint.yaw) && close(roll, joint.roll);
        }

        private static boolean close(float expected, float actual) {
            return Math.abs(expected - actual) <= EPSILON;
        }
    }
}
