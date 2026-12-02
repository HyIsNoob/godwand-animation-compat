package net.godwand.animationcompat.compat.ysm;

import net.godwand.api.GodWandApi;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel.ArmPose;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.UseAnim;

import java.util.List;

final class YsmVanillaSampler {
    private PlayerModel<AbstractClientPlayer> model;
    private List<ModelPart> joints;

    Snapshot sample(AbstractClientPlayer player, float partialTick) {
        if (model == null) {
            model = new PlayerModel<>(Minecraft.getInstance().getEntityModels().bakeLayer(ModelLayers.PLAYER), false);
            joints = List.of(model.body, model.head, model.leftArm, model.rightArm, model.leftLeg, model.rightLeg);
        }
        joints.forEach(ModelPart::resetPose);
        model.crouching = player.isCrouching();
        model.riding = player.isPassenger();
        model.young = player.isBaby();
        model.attackTime = player.getAttackAnim(partialTick);
        model.leftArmPose = player.getItemInHand(handFor(player, HumanoidArm.LEFT)).isEmpty() ? ArmPose.EMPTY : ArmPose.ITEM;
        model.rightArmPose = player.getItemInHand(handFor(player, HumanoidArm.RIGHT)).isEmpty() ? ArmPose.EMPTY : ArmPose.ITEM;
        if (usesVanillaBow(player)) {
            if (player.getUsedItemHand() == handFor(player, HumanoidArm.LEFT)) model.leftArmPose = ArmPose.BOW_AND_ARROW;
            else model.rightArmPose = ArmPose.BOW_AND_ARROW;
        }
        float stride = model.riding ? 0 : Math.min(player.walkAnimation.speed(partialTick), 1);
        float walk = model.riding ? 0 : player.walkAnimation.position(partialTick);
        float bodyYaw = Mth.rotLerp(partialTick, player.yBodyRotO, player.yBodyRot);
        float headYaw = Mth.wrapDegrees(player.getViewYRot(partialTick) - bodyYaw);
        model.prepareMobModel(player, walk, stride, partialTick);
        model.setupAnim(player, walk, stride, player.tickCount + partialTick, headYaw, player.getViewXRot(partialTick));
        return new Snapshot(model.body.storePose(), model.head.storePose(), model.leftArm.storePose(), model.rightArm.storePose(),
                model.leftLeg.storePose(), model.rightLeg.storePose());
    }

    static boolean usesVanillaBow(AbstractClientPlayer player) {
        var item = player.getUseItem();
        return player.isUsingItem() && GodWandApi.isGodWand(item) && item.getUseAnimation() == UseAnim.BOW;
    }

    private static InteractionHand handFor(AbstractClientPlayer player, HumanoidArm arm) {
        return player.getMainArm() == arm ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
    }

    record Snapshot(PartPose torso, PartPose head, PartPose leftArm, PartPose rightArm, PartPose leftLeg, PartPose rightLeg) {}
}
