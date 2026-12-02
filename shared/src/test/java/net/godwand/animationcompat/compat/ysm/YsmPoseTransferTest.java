package net.godwand.animationcompat.compat.ysm;

import org.joml.Matrix3f;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class YsmPoseTransferTest {
    @Test
    void fugaShoulderTurnDoesNotRotateTheAimingArmTwice() {
        var body = YsmPoseTransfer.vanillaRotation(0, .85f, 0);
        var arm = YsmPoseTransfer.vanillaRotation(-1.57f, .1f, 0);
        assertWorldRotation(body, arm);
    }

    @Test
    void atomicHeadAndSwordRainArmsKeepTheirWorldOrientation() {
        var body = YsmPoseTransfer.vanillaRotation(.04f, -.12f, -.035f);
        assertWorldRotation(body, YsmPoseTransfer.vanillaRotation(-.6f, .21f, .12f));
        assertWorldRotation(body, YsmPoseTransfer.vanillaRotation(-.25f, 0, -2.45f));
    }

    @Test
    void fugaRitualFitsTheDefaultModelsNarrowerShoulders() {
        float yaw = YsmPoseTransfer.fugaRitualYaw(.55f, 1);
        assertTrue(yaw > 0 && yaw < .31f);
        assertEquals(-yaw, YsmPoseTransfer.fugaRitualYaw(-.55f, 1), .00001f);
        assertEquals(.55f, YsmPoseTransfer.fugaRitualYaw(.55f, 0));
    }

    @Test
    void atomicHandsMeetWithoutCrossing() {
        float left = handX(-1, -2.16f, YsmPoseTransfer.fittedGripYaw(.64f), -.02f);
        float right = handX(1, -2.2f, YsmPoseTransfer.fittedGripYaw(-.64f), .02f);
        assertTrue(left < right && right - left < 1.2f);
        assertTrue(Math.abs(right) < .65f);
    }

    @Test
    void silentGateBendsTheElbowAndBringsTheWristToTheLips() {
        var shush = YsmPoseTransfer.shush(-1.78f, .6f, -.04f);
        var arm = shush.arm();
        var forearm = shush.forearm();
        var shoulder = new Matrix3f().rotationZYX(arm.z(), arm.y(), arm.x());
        var elbow = shoulder.transform(new Vector3f(-.725f, -5.95f, .025f)).add(-3.4f, 31.025f, 0);
        var wrist = shoulder.rotateZYX(forearm.z(), forearm.y(), forearm.x())
                .transform(new Vector3f(0, -5.5f, 0)).add(elbow);
        assertEquals(.1f, wrist.x, .1f);
        assertEquals(33.75f, wrist.y, .1f);
        assertEquals(-4.9f, wrist.z, .1f);
    }

    private static float handX(float side, float pitch, float yaw, float roll) {
        var shoulderToWrist = new Vector3f(.725f * side, -11.45f, .025f);
        return 3.4f * side + YsmPoseTransfer.vanillaRotation(pitch, yaw, roll).transform(shoulderToWrist).x;
    }

    private static void assertWorldRotation(Matrix3f parent, Matrix3f pose) {
        var local = YsmPoseTransfer.localRotation(parent, pose);
        var result = new Matrix3f(parent).rotateZYX(local.z(), local.y(), local.x());
        for (int column = 0; column < 3; column++) {
            for (int row = 0; row < 3; row++) {
                assertEquals(pose.get(column, row), result.get(column, row), .00001f);
            }
        }
    }
}
