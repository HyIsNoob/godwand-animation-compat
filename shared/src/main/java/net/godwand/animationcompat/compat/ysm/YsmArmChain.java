package net.godwand.animationcompat.compat.ysm;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

record YsmArmChain(int[] parents, int upper, int forearm, int hand) {
    static YsmArmChain find(String side, List<?> path, Map<Integer, Bone> bones) {
        if (path == null || path.size() < 3 || new HashSet<>(path).size() != path.size()) return null;
        String armName = side + "Arm";
        String handName = side + "Hand";
        String otherSide = "Left".equals(side) ? "Right" : "Left";
        String otherHandName = otherSide + "Hand";
        String otherArmName = otherSide + "Arm";
        String otherForearmName = otherSide + "ForeArm";
        String otherLocatorName = otherHandName + "Locator";
        int armAt = -1;
        List<Bone> chain = new ArrayList<>(path.size());
        for (Object id : path) {
            Bone bone = bones.get(id);
            if (bone == null || bone.name() == null) return null;
            String name = bone.name();
            if (otherArmName.equals(name) || otherForearmName.equals(name)
                    || otherLocatorName.equals(name) || isHand(name, otherHandName)) return null;
            if (armName.equals(name)) {
                if (armAt >= 0) return null;
                armAt = chain.size();
            }
            chain.add(bone);
        }

        int locatorAt = chain.size() - 1;
        if (armAt < 0 || armAt + 2 > locatorAt
                || !(side + "ForeArm").equals(chain.get(armAt + 1).name())
                || !(handName + "Locator").equals(chain.get(locatorAt).name())) return null;
        int hand = -1;
        if (armAt + 2 < locatorAt) {
            Bone wrist = chain.get(armAt + 2);
            if (!isHand(wrist.name(), handName)) return null;
            // Extra joints between the wrist and item locator belong to the pack's animation.
            hand = wrist.index();
        }
        int[] parents = new int[armAt];
        for (int i = 0; i < armAt; i++) {
            parents[i] = chain.get(i).index();
        }
        return new YsmArmChain(parents, chain.get(armAt).index(), chain.get(armAt + 1).index(), hand);
    }

    private static boolean isHand(String name, String prefix) {
        return name.startsWith(prefix) && name.substring(prefix.length()).chars().allMatch(Character::isDigit);
    }

    static int[] writable(YsmArmChain left, YsmArmChain right) {
        if (left == null) return right == null ? new int[0] : right.writable();
        int[] leftSlots = left.writable();
        if (right == null) return leftSlots;
        int[] rightSlots = right.writable();
        int[] slots = Arrays.copyOf(leftSlots, leftSlots.length + rightSlots.length);
        System.arraycopy(rightSlots, 0, slots, leftSlots.length, rightSlots.length);
        return slots;
    }

    private int[] writable() {
        return hand < 0 ? new int[]{upper, forearm} : new int[]{upper, forearm, hand};
    }

    record Bone(String name, int index) {}
}
