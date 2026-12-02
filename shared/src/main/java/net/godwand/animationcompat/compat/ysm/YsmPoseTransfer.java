package net.godwand.animationcompat.compat.ysm;

import org.joml.Matrix3f;

final class YsmPoseTransfer {
    private static final float DEGREES = (float) (Math.PI / 180);
    // YSM Default's split arm can bring the hand to the lips without pointing the whole arm at the face.
    private static final Rotation SHUSH_ARM = new Rotation(74 * DEGREES, -10.3f * DEGREES, -.3f * DEGREES);
    private static final Rotation SHUSH_FOREARM = new Rotation(73.9f * DEGREES, -38.1f * DEGREES, 49.3f * DEGREES);

    private YsmPoseTransfer() {}

    static Matrix3f vanillaRotation(float pitch, float yaw, float roll) {
        // Vanilla scales its model by (-1, -1, 1) before drawing. YSM already uses the render axes.
        return new Matrix3f().rotationZYX(roll, -yaw, -pitch);
    }

    static Rotation localRotation(Matrix3f parent, Matrix3f desired) {
        var local = new Matrix3f(parent).transpose().mul(desired);
        float yaw = (float) Math.asin(Math.max(-1, Math.min(1, -local.m02())));
        if (Math.abs(local.m02()) >= .9999999f) {
            return new Rotation(0, yaw, (float) Math.atan2(-local.m10(), local.m11()));
        }
        return new Rotation((float) Math.atan2(local.m12(), local.m22()), yaw, (float) Math.atan2(local.m01(), local.m00()));
    }

    static float fugaRitualYaw(float yaw, float ritualWeight) {
        // YSM Default has narrower shoulders and longer arms. Keep the palms from passing each other.
        float fitted = (float) Math.asin(Math.sin(yaw) * .53f);
        return yaw + ritualWeight * (fitted - yaw);
    }

    static float fittedGripYaw(float yaw) {
        return (float) Math.asin(Math.sin(yaw) * .64f);
    }

    static Shush shush(float pitch, float yaw, float roll) {
        float weight = Math.max(0, Math.min(1, yaw / .6f));
        return new Shush(new Rotation(
                -pitch + weight * (SHUSH_ARM.x() + pitch),
                -yaw + weight * (SHUSH_ARM.y() + yaw),
                roll + weight * (SHUSH_ARM.z() - roll)),
                new Rotation(weight * SHUSH_FOREARM.x(), weight * SHUSH_FOREARM.y(), weight * SHUSH_FOREARM.z()));
    }

    record Shush(Rotation arm, Rotation forearm) {}
    record Rotation(float x, float y, float z) {}
}
