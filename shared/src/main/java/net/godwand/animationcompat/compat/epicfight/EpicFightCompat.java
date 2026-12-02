package net.godwand.animationcompat.compat.epicfight;

import net.godwand.animationcompat.ClientCompat;
import net.godwand.animationcompat.Integration;
import net.godwand.animationcompat.Platform;
import net.godwand.animationcompat.compat.ysm.YsmCompat;
import net.godwand.api.client.GodWandClientApi;
import net.godwand.api.client.GodWandClientApi.CastPose;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.LivingEntity;
import yesman.epicfight.api.asset.AssetAccessor;
import yesman.epicfight.api.client.animation.Layer;
import yesman.epicfight.api.animation.types.StaticAnimation;
import yesman.epicfight.gameasset.Animations;
import yesman.epicfight.api.client.camera.EpicFightCameraAPI;
import yesman.epicfight.client.world.capabilites.entitypatch.player.AbstractClientPlayerPatch;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;

import java.util.Map;
import java.util.WeakHashMap;

public final class EpicFightCompat {
    private static final Integration MOD = Integration.EPIC_FIGHT;
    private final Map<AbstractClientPlayer, CastPose> playing = new WeakHashMap<>();

    private EpicFightCompat() {}

    public static void install() {
        var compat = new EpicFightCompat();
        Platform.installEpicCamera();
        GodWandClientApi.registerPoseSuppressor((entity, state) ->
                !YsmCompat.isSamplingVanillaPose(entity) && isPatched(entity));
        ClientCompat.addFrameHook(MOD, compat::update);
    }

    public static boolean isPatched(LivingEntity entity) {
        if (!ClientCompat.enabled(MOD) || !(entity instanceof AbstractClientPlayer player)) return false;
        try {
            var patch = patch(player);
            return patch != null && patch.overrideRender();
        } catch (RuntimeException | LinkageError failure) {
            ClientCompat.disable(MOD, failure);
            return false;
        }
    }

    private static AbstractClientPlayerPatch<?> patch(AbstractClientPlayer player) {
        var patch = EpicFightCapabilities.getPlayerPatch(player);
        return patch instanceof AbstractClientPlayerPatch<?> clientPatch ? clientPatch : null;
    }

    private void update(AbstractClientPlayer player, float partialTick) {
        if (player == Minecraft.getInstance().player && GodWandClientApi.isCameraHijacked()) {
            EpicFightCameraAPI.getInstance().setLockOn(false);
        }
        var patch = patch(player);
        if (patch == null) return;
        CastPose pose = !YsmCompat.isModelActive(player) && patch.overrideRender()
                ? GodWandClientApi.getEntityCastState(player, partialTick).pose()
                : CastPose.NONE;
        CastPose previous = playing.getOrDefault(player, CastPose.NONE);
        if (previous == pose) return;

        var animator = patch.getClientAnimator();
        if (animator == null) return;
        Layer layer = animator.getCompositeLayer(Layer.Priority.HIGHEST);
        if (layer == null) return;

        if (pose == CastPose.NONE) {
            playing.remove(player);
            var lastClip = clip(previous);
            if (lastClip != null && (layer.animationPlayer.getRealAnimation() == lastClip
                    || layer.getNextAnimation() == lastClip)) {
                layer.off(patch);
            }
        } else {
            var next = clip(pose);
            if (next != null) {
                layer.playAnimation(next, patch, 0f);
                playing.put(player, pose);
            }
        }
    }

    private static AssetAccessor<? extends StaticAnimation> clip(CastPose pose) {
        return switch (pose) {
            case NONE -> null;
            case HOLDING_WAND -> Animations.BIPED_HOLD_SPEAR;
            case CHARGING_GENERIC, SILENT_GATE_BUILD, SWORD_RAIN_BUILD -> Animations.BIPED_JAVELIN_AIM;
            case ATOMIC_CHARGE, BLOCK_DOMINION_IDLE -> Animations.SPEAR_GUARD;
            case ATOMIC_RELEASE, SILENT_GATE_COMMAND, SWORD_RAIN_COMMAND -> Animations.BIPED_JAVELIN_THROW;
            case FUGA_DRAW -> Animations.BIPED_BOW_AIM;
            case FUGA_FIRE -> Animations.BIPED_BOW_SHOT;
            case BLUE_HOLD -> Animations.BIPED_HOLD_CROSSBOW;
            case RED_CHARGE, BLOCK_DOMINION_VOLLEY -> Animations.BIPED_CROSSBOW_AIM;
            case PURPLE_SHOT -> Animations.BIPED_CROSSBOW_SHOT;
            case BLOCK_DOMINION_FLYING -> Animations.BIPED_FLYING;
        };
    }
}
