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
import net.godwand.animationcompat.compat.emf.EmfCompat;
import net.godwand.animationcompat.compat.ysm.YsmCompat;
import net.godwand.api.client.GodWandClientApi;
import net.godwand.api.client.GodWandClientApi.CastPose;
import net.godwand.api.client.GodWandClientApi.EntityCastState;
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
            if (!ClientCompat.enabled(MOD) || YsmCompat.isSamplingVanillaPose(entity)
                    || !(entity instanceof AbstractClientPlayer player)) return false;
            try {
                return compat.shouldSuppressPose(player, state);
            } catch (RuntimeException | LinkageError failure) {
                ClientCompat.disable(MOD, failure);
                return false;
            }
        });
        ClientCompat.addFrameHook(MOD, compat::update);
    }

    private boolean shouldSuppressPose(AbstractClientPlayer player, EntityCastState state) {
        if (EmfCompat.usesNativePose(state) || CastClips.isNewDomainPose(state.pose())
                || CastClips.usesNativeCrimsonPose(state)) return false;
        if (CastClips.isIceDomain(state.pose())) {
            var layer = layers.get(player);
            return layer != null && layer.pose == state.pose() && layer.animation.isActive();
        }
        if (!ClientCompat.enabled(Integration.BETTER_COMBAT)) {
            return !CastClips.usesNativeFugaChargePose(state) && PlayerAnimationAccess.getPlayerAnimLayer(player).isActive();
        }
        CastPose pose = PlayerAnimatorPose.select(state, true);
        Layer layer = layers.get(player);
        return pose != CastPose.NONE && layer != null && layer.pose == pose && layer.animation.isActive();
    }

    private void update(AbstractClientPlayer player, float partialTick) {
        var cast = GodWandClientApi.getEntityCastState(player, partialTick);
        boolean betterCombat = ClientCompat.enabled(Integration.BETTER_COMBAT);
        CastPose pose = EmfCompat.usesNativePose(cast) || YsmCompat.isModelActive(player)
                ? CastPose.NONE : PlayerAnimatorPose.select(cast, betterCombat);
        Layer layer = layers.get(player);
        if (pose == CastPose.NONE && layer == null) return;
        if (layer == null) {
            layer = new Layer();
            layers.put(player, layer);
        }
        if (layer.pose == pose) return;
        layer.pose = pose;
        if (pose != CastPose.NONE) {
            int priority = pose == CastPose.HOLDING_WAND && betterCombat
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
            int startTick = CastClips.isIceDomain(pose) ? Math.max(0, (int) cast.ageTicks()) : 0;
            layer.animation.setAnimation(new KeyframeAnimationPlayer(clip, startTick));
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
