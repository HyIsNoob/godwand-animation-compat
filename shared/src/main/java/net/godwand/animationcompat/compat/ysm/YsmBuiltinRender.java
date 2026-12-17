package net.godwand.animationcompat.compat.ysm;

import net.godwand.animationcompat.CastClips;
import net.godwand.api.GodWandSkill;
import net.godwand.api.client.GodWandClientApi;
import net.godwand.api.client.GodWandClientApi.CastPose;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import org.joml.Matrix3f;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

final class YsmBuiltinRender {
    private static final int STRIDE = 12;
    private static final int ROTATION_AND_POSITION = 6;
    private static final YsmPoseTransfer.Rotation NEUTRAL = new YsmPoseTransfer.Rotation(0, 0, 0);
    private final YsmVanillaSampler sampler = new YsmVanillaSampler();
    private final Map<Object, Rig> rigs = new WeakHashMap<>();
    private final Map<Object, PoseRestore> pendingRestore = new IdentityHashMap<>();
    private final boolean customArmsEnabled;
    private final Method owner;
    private final Method modelId;
    private final Method state;
    private final Method mesh;
    private final Method transforms;
    private final Method bones;
    private final Method boneName;
    private final Method boneId;
    private final Method[] bindJointValues;
    private final Field leftHandPath;
    private final Field rightHandPath;
    private final Field headPath;

    YsmBuiltinRender(Class<?> context, String ownerName, String modelIdName, String stateName,
                     String meshName, String transformsName, String bonesName, String boneName,
                     Class<?> boneType, String boneIdName, String[] bindJointNames,
                     String leftHandPathName, String rightHandPathName, String headPathName,
                     boolean customArmsEnabled) throws ReflectiveOperationException {
        this.customArmsEnabled = customArmsEnabled;
        owner = context.getMethod(ownerName);
        modelId = context.getMethod(modelIdName);
        state = context.getMethod(stateName);
        mesh = state.getReturnType().getMethod(meshName);
        transforms = state.getReturnType().getMethod(transformsName);
        bones = mesh.getReturnType().getMethod(bonesName);
        this.boneName = boneType.getMethod(boneName);
        boneId = boneType.getMethod(boneIdName);
        bindJointValues = new Method[bindJointNames.length];
        for (int i = 0; i < bindJointNames.length; i++) {
            bindJointValues[i] = boneType.getMethod(bindJointNames[i]);
        }
        leftHandPath = mesh.getReturnType().getField(leftHandPathName);
        rightHandPath = mesh.getReturnType().getField(rightHandPathName);
        headPath = mesh.getReturnType().getField(headPathName);
    }

    void apply(YsmModelAccess access, Object context, float partialTick) throws ReflectiveOperationException {
        if (!(owner.invoke(context) instanceof AbstractClientPlayer player)
                || access.activeModel(player) != context) return;
        var cast = GodWandClientApi.getEntityCastState(player, partialTick);
        if (cast.pose() == CastPose.NONE || pendingRestore.containsKey(context)) return;
        boolean bow = YsmVanillaSampler.usesVanillaBow(player);
        // Red's recoil can continue after its charge state has cleared.
        if (cast.pose() == CastPose.HOLDING_WAND && cast.skill() != GodWandSkill.PURPLE
                && !CastClips.usesNativeCrimsonPose(cast) && !bow) return;

        Object frame = state.invoke(context);
        if (frame == null) return;
        Object geometry = mesh.invoke(frame);
        if (geometry == null) return;
        float[] buffer = (float[]) transforms.invoke(frame);
        Rig rig = rigs.get(geometry);
        if (rig == null) {
            rig = findRig(geometry);
            rigs.put(geometry, rig);
        }
        boolean defaultRig = rig.defaultCompatible() || "default".equals(modelId.invoke(context));
        if (buffer == null || buffer.length != rig.boneCount() * STRIDE) return;
        if (defaultRig ? rig.index("LeftArm") < 0 || rig.index("RightArm") < 0
                : !customArmsEnabled || rig.armSlots().length == 0) return;

        var idle = sampler.sample(player, partialTick);
        var pose = YsmCompat.sampleVanillaPose(sampler, player, partialTick);
        if (!changed(idle.leftArm(), pose.leftArm()) && !changed(idle.rightArm(), pose.rightArm())) {
            var fallback = YsmIceDomainPose.fallback(cast);
            if (fallback != null && cast.ageTicks() > 0) {
                boolean leftMain = player.getMainArm() == HumanoidArm.LEFT;
                var main = leftMain ? pose.leftArm() : pose.rightArm();
                var off = leftMain ? pose.rightArm() : pose.leftArm();
                float side = leftMain ? -1 : 1;
                var mainPose = armOffset(main, fallback.mainPitch(), side * fallback.mainYaw(), side * fallback.roll());
                var offPose = armOffset(off, fallback.offPitch(), side * fallback.offYaw(), -side * fallback.roll());
                pose = new YsmVanillaSampler.Snapshot(pose.torso(), pose.head(),
                        leftMain ? mainPose : offPose, leftMain ? offPose : mainPose, pose.leftLeg(), pose.rightLeg());
            }
        }
        // A retained Block Dominion formation may take priority over a new bow charge in the cast state.
        boolean left = bow || changed(idle.leftArm(), pose.leftArm());
        boolean right = bow || changed(idle.rightArm(), pose.rightArm());
        boolean torso = changed(idle.torso(), pose.torso());
        boolean head = changed(idle.head(), pose.head());
        boolean leftLeg = changed(idle.leftLeg(), pose.leftLeg());
        boolean rightLeg = changed(idle.rightLeg(), pose.rightLeg());
        if (!left && !right && !torso && !head && !leftLeg && !rightLeg) {
            // God Wand 1.8.1 can still apply poses inside HumanoidModel when suppression is active.
            switch (cast.pose()) {
                case FUGA_DRAW, FUGA_FIRE, ATOMIC_CHARGE, ATOMIC_RELEASE,
                        SILENT_GATE_BUILD, SILENT_GATE_COMMAND, SWORD_RAIN_BUILD, SWORD_RAIN_COMMAND -> {
                    left = right = torso = head = true;
                }
                case BLOCK_DOMINION_FLYING, BLOCK_DOMINION_VOLLEY -> {
                    left = right = head = true;
                }
                case BLUE_HOLD, RED_CHARGE, PURPLE_SHOT -> {
                    left = player.getMainArm() == HumanoidArm.LEFT;
                    right = !left;
                }
                default -> { return; }
            }
        }
        // Casts can lock the player in place while YSM still plays its own bent-knee or airborne pose.
        boolean castStance = cast.casting() || bow;
        if (!defaultRig) {
            left &= rig.leftArm() != null;
            right &= rig.rightArm() != null;
            if (!left && !right) return;
        }

        // Keep the override on YSM's live buffer only while it draws the model and attached items.
        pendingRestore.put(context, new PoseRestore(buffer, defaultRig ? rig.writable() : rig.armSlots()));
        Matrix3f trunk = defaultRig ? chain(rig, buffer, "Root", "MAllBody", "AllBody") : null;
        Matrix3f upper = defaultRig ? chain(trunk, rig, buffer, "UpBody") : null;
        if (defaultRig) {
            if (torso) write(rig, buffer, "UpperBody", YsmPoseTransfer.localRotation(upper, rotation(pose.torso())));
            rotate(upper, rig, buffer, "UpperBody");
        }
        if (left || right) {
            Matrix3f shoulders = defaultRig ? chain(upper, rig, buffer, "Arm") : null;
            float ritual = cast.pose() == CastPose.FUGA_DRAW ? 1 - CastClips.fugaBowBlend(cast.ageTicks()) : 0;
            float leftYaw = pose.leftArm().yRot;
            float rightYaw = pose.rightArm().yRot;
            boolean atomicGrip = cast.skill() == GodWandSkill.ATOMIC && leftYaw > 0 && rightYaw < 0;
            boolean gripLeft = (player.getUsedItemHand() == InteractionHand.MAIN_HAND) == (player.getMainArm() == HumanoidArm.LEFT);
            if (atomicGrip) {
                leftYaw = YsmPoseTransfer.fittedGripYaw(leftYaw);
                rightYaw = YsmPoseTransfer.fittedGripYaw(rightYaw);
            }
            if (left) {
                if (defaultRig && cast.pose() == CastPose.SILENT_GATE_BUILD && leftYaw > 0) {
                    shush(rig, buffer, shoulders, pose.leftArm());
                } else {
                    arm(rig, defaultRig ? null : rig.leftArm(), buffer, shoulders, "Left", pose.leftArm(),
                            YsmPoseTransfer.fugaRitualYaw(leftYaw, ritual), atomicGrip && gripLeft);
                }
            }
            if (right) arm(rig, defaultRig ? null : rig.rightArm(), buffer, shoulders, "Right", pose.rightArm(),
                    YsmPoseTransfer.fugaRitualYaw(rightYaw, ritual), atomicGrip && !gripLeft);
        }
        // For alternate rigs, the pack still animates the torso, head and legs.
        if (!defaultRig) return;
        if (head || torso) {
            Matrix3f neck = chain(upper, rig, buffer, "AllHead", "MHead");
            write(rig, buffer, "Head", YsmPoseTransfer.localRotation(neck, rotation(pose.head())));
        }
        if (castStance || leftLeg || rightLeg) {
            Matrix3f hips = chain(trunk, rig, buffer, "DownBody", "Leg");
            if (castStance || leftLeg) leg(rig, buffer, hips, "Left", pose.leftLeg());
            if (castStance || rightLeg) leg(rig, buffer, hips, "Right", pose.rightLeg());
        }
    }

    void restore(Object context) {
        PoseRestore pose = pendingRestore.remove(context);
        if (pose != null) pose.restore();
    }

    private Rig findRig(Object geometry) throws ReflectiveOperationException {
        List<?> ordered = (List<?>) bones.invoke(geometry);
        Map<String, Integer> indices = new HashMap<>();
        Map<String, YsmDefaultRig.Joint> joints = new HashMap<>();
        Map<String, Integer> bindJointIds = new HashMap<>();
        Map<Integer, YsmArmChain.Bone> bonesById = new HashMap<>();
        boolean duplicateJoint = false;
        for (int i = 0; i < ordered.size(); i++) {
            Object bone = ordered.get(i);
            String name = (String) boneName.invoke(bone);
            int id = (int) boneId.invoke(bone);
            bonesById.put(id, new YsmArmChain.Bone(name, i));
            Integer previous = indices.put(name, i);
            if (name == null || !YsmDefaultRig.JOINTS.containsKey(name)) continue;
            duplicateJoint |= previous != null;
            bindJointIds.put(name, id);
            joints.put(name, new YsmDefaultRig.Joint(
                    (float) bindJointValues[0].invoke(bone), (float) bindJointValues[1].invoke(bone),
                    (float) bindJointValues[2].invoke(bone), (float) bindJointValues[3].invoke(bone),
                    (float) bindJointValues[4].invoke(bone), (float) bindJointValues[5].invoke(bone)));
        }
        int[] writable = List.of("UpperBody", "Head", "LeftArm", "LeftForeArm", "LeftHand",
                        "RightArm", "RightForeArm", "RightHand", "LeftLeg", "LeftLowerLeg", "LeftFoot",
                        "RightLeg", "RightLowerLeg", "RightFoot").stream()
                .filter(indices::containsKey).mapToInt(indices::get).toArray();
        var leftPath = (List<?>) leftHandPath.get(geometry);
        var rightPath = (List<?>) rightHandPath.get(geometry);
        boolean defaultCompatible = !duplicateJoint && YsmDefaultRig.matches(joints)
                && YsmDefaultRig.matchesAnchorPaths(bindJointIds, leftPath, rightPath, (List<?>) headPath.get(geometry));
        var leftArm = defaultCompatible ? null : YsmArmChain.find("Left", leftPath, bonesById);
        var rightArm = defaultCompatible ? null : YsmArmChain.find("Right", rightPath, bonesById);
        int[] armSlots = YsmArmChain.writable(leftArm, rightArm);
        return new Rig(ordered.size(), indices, writable, defaultCompatible, leftArm, rightArm, armSlots);
    }

    private static boolean changed(PartPose from, PartPose to) {
        return from.xRot != to.xRot || from.yRot != to.yRot || from.zRot != to.zRot;
    }

    private static PartPose armOffset(PartPose base, float pitch, float yaw, float roll) {
        float radians = (float) (Math.PI / 180);
        return PartPose.offsetAndRotation(base.x, base.y, base.z,
                base.xRot + pitch * radians, base.yRot + yaw * radians, base.zRot + roll * radians);
    }

    private static Matrix3f rotation(PartPose part) {
        return YsmPoseTransfer.vanillaRotation(part.xRot, part.yRot, part.zRot);
    }

    private static void arm(Rig rig, YsmArmChain custom, float[] buffer, Matrix3f shoulders, String side, PartPose part,
                            float yaw, boolean keepItemDirection) {
        int upper = rig.index(side + "Arm");
        int forearm = rig.index(side + "ForeArm");
        int hand = rig.index(side + "Hand");
        if (custom != null) {
            shoulders = new Matrix3f();
            for (int parent : custom.parents()) rotate(shoulders, buffer, parent);
            upper = custom.upper();
            forearm = custom.forearm();
            hand = custom.hand();
        }
        // A forearm locator has no wrist joint to undo the fitted grip's yaw.
        if (custom != null && hand < 0 && keepItemDirection) yaw = part.yRot;
        var target = YsmPoseTransfer.vanillaRotation(part.xRot, yaw, part.zRot);
        write(buffer, upper, YsmPoseTransfer.localRotation(shoulders, target));
        write(buffer, forearm, NEUTRAL);
        // Move the grip toward the center without tilting the sword away from the original spell.
        write(buffer, hand, keepItemDirection ? YsmPoseTransfer.localRotation(target, rotation(part)) : NEUTRAL);
    }

    private static void shush(Rig rig, float[] buffer, Matrix3f shoulders, PartPose part) {
        var pose = YsmPoseTransfer.shush(part.xRot, part.yRot, part.zRot);
        var arm = pose.arm();
        var target = new Matrix3f().rotationZYX(arm.z(), arm.y(), arm.x());
        write(rig, buffer, "LeftArm", YsmPoseTransfer.localRotation(shoulders, target));
        write(rig, buffer, "LeftForeArm", pose.forearm());
        write(rig, buffer, "LeftHand", NEUTRAL);
    }

    private static void leg(Rig rig, float[] buffer, Matrix3f hips, String side, PartPose part) {
        String thigh = side + "Leg";
        String shin = side + "LowerLeg";
        String foot = side + "Foot";
        write(rig, buffer, thigh, YsmPoseTransfer.localRotation(hips, rotation(part)));
        write(rig, buffer, shin, NEUTRAL);
        write(rig, buffer, foot, NEUTRAL);
        resetPosition(rig, buffer, thigh);
        resetPosition(rig, buffer, shin);
        resetPosition(rig, buffer, foot);
    }

    private static void resetPosition(Rig rig, float[] buffer, String name) {
        int index = rig.index(name);
        if (index < 0) return;
        int i = index * STRIDE;
        buffer[i + 3] = 0;
        buffer[i + 4] = 0;
        buffer[i + 5] = 0;
    }

    private static Matrix3f chain(Rig rig, float[] buffer, String... names) {
        return chain(new Matrix3f(), rig, buffer, names);
    }

    private static Matrix3f chain(Matrix3f parent, Rig rig, float[] buffer, String... names) {
        Matrix3f result = new Matrix3f(parent);
        for (String name : names) rotate(result, rig, buffer, name);
        return result;
    }

    private static void rotate(Matrix3f matrix, Rig rig, float[] buffer, String name) {
        rotate(matrix, buffer, rig.index(name));
    }

    private static void rotate(Matrix3f matrix, float[] buffer, int index) {
        if (index < 0) return;
        int i = index * STRIDE;
        matrix.rotateZYX(buffer[i + 2], buffer[i + 1], buffer[i]);
    }

    private static void write(Rig rig, float[] buffer, String name, YsmPoseTransfer.Rotation value) {
        write(buffer, rig.index(name), value);
    }

    private static void write(float[] buffer, int index, YsmPoseTransfer.Rotation value) {
        if (index < 0) return;
        int i = index * STRIDE;
        buffer[i] = value.x();
        buffer[i + 1] = value.y();
        buffer[i + 2] = value.z();
    }

    private record Rig(int boneCount, Map<String, Integer> indices, int[] writable, boolean defaultCompatible,
                       YsmArmChain leftArm, YsmArmChain rightArm, int[] armSlots) {
        int index(String name) {
            return indices.getOrDefault(name, -1);
        }
    }

    private record PoseRestore(float[] buffer, int[] indices, float[] saved) {
        PoseRestore(float[] buffer, int[] indices) {
            this(buffer, indices, new float[indices.length * ROTATION_AND_POSITION]);
            for (int i = 0; i < indices.length; i++) {
                System.arraycopy(buffer, indices[i] * STRIDE, saved, i * ROTATION_AND_POSITION, ROTATION_AND_POSITION);
            }
        }

        void restore() {
            for (int i = 0; i < indices.length; i++) {
                System.arraycopy(saved, i * ROTATION_AND_POSITION, buffer, indices[i] * STRIDE, ROTATION_AND_POSITION);
            }
        }
    }
}
