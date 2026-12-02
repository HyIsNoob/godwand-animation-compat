package net.godwand.animationcompat.compat.playeranimator;

import dev.kosmx.playerAnim.api.layered.KeyframeAnimationPlayer;
import dev.kosmx.playerAnim.core.data.KeyframeAnimation;
import dev.kosmx.playerAnim.api.layered.IAnimation;
import dev.kosmx.playerAnim.api.layered.ModifierLayer;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationRegistry;
import net.godwand.animationcompat.CastClips;
import net.godwand.animationcompat.ClientCompat;
import net.godwand.animationcompat.Integration;
import net.godwand.animationcompat.Platform;
import net.godwand.animationcompat.compat.epicfight.EpicFightCompat;
import net.godwand.animationcompat.compat.ysm.YsmCompat;
import net.godwand.api.client.GodWandClientApi;
import net.godwand.api.client.GodWandClientApi.CastPose;
import net.minecraft.client.player.AbstractClientPlayer;

import java.util.Map;
import java.util.WeakHashMap;

public final class PlayerAnimatorCompat {
    private static final Integration MOD = Integration.PLAYER_ANIMATOR;
    private static final int CAST_PRIORITY = 5000;
    // Better Combat uses priority 2000 for melee attacks.
    private static final int COMBAT_HOLD_PRIORITY = 1000;
    private final Map<AbstractClientPlayer, Layer> layers = new WeakHashMap<>();

    private PlayerAnimatorCompat() {}

    public static void install() {
        var compat = new PlayerAnimatorCompat();
        GodWandClientApi.registerPoseSuppressor((entity, state) -> {
            if (!ClientCompat.enabled(MOD) || YsmCompat.isSamplingVanillaPose(entity) || CastClips.usesNativeFugaChargePose(state)
                    || !(entity instanceof AbstractClientPlayer player)) return false;
            try {
                return PlayerAnimationAccess.getPlayerAnimLayer(player).isActive();
            } catch (RuntimeException | LinkageError failure) {
                ClientCompat.disable(MOD, failure);
                return false;
            }
        });
        ClientCompat.addFrameHook(MOD, compat::update);
    }

    private void update(AbstractClientPlayer player, float partialTick) {
        boolean epicRenderer = ClientCompat.enabled(Integration.EPIC_FIGHT) && EpicFightCompat.isPatched(player);
        var cast = GodWandClientApi.getEntityCastState(player, partialTick);
        CastPose pose = epicRenderer || YsmCompat.isModelActive(player) || CastClips.usesNativeFugaChargePose(cast)
                ? CastPose.NONE : cast.pose();
        Layer layer = layers.get(player);
        if (pose == CastPose.NONE && layer == null) return;
        if (layer == null) {
            layer = new Layer();
            layers.put(player, layer);
        }
        if (layer.pose == pose) return;
        layer.pose = pose;
        if (pose != CastPose.NONE) {
            int priority = pose == CastPose.HOLDING_WAND && ClientCompat.enabled(Integration.BETTER_COMBAT)
                    ? COMBAT_HOLD_PRIORITY : CAST_PRIORITY;
            if (layer.priority != priority) {
                var stack = PlayerAnimationAccess.getPlayerAnimLayer(player);
                stack.removeLayer(layer.animation);
                stack.addAnimLayer(priority, layer.animation);
                layer.priority = priority;
            }
        }
        String path = CastClips.path(pose);
        if (path == null) {
            layer.animation.setAnimation(null);
            return;
        }
        Object asset = PlayerAnimationRegistry.getAnimation(Platform.id(path));
        if (asset instanceof KeyframeAnimation clip) {
            layer.animation.setAnimation(new KeyframeAnimationPlayer(clip));
        } else {
            layer.animation.setAnimation(null);
            ClientCompat.LOGGER.warn("Missing PlayerAnimator cast clip {}", path);
        }
    }

    private static final class Layer {
        final ModifierLayer<IAnimation> animation = new ModifierLayer<>();
        CastPose pose = CastPose.NONE;
        int priority = -1;
    }
}
