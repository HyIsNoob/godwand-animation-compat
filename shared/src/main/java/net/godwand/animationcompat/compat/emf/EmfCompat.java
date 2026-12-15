package net.godwand.animationcompat.compat.emf;

import net.godwand.animationcompat.ClientCompat;
import net.godwand.animationcompat.Integration;
import net.godwand.api.client.GodWandClientApi;
import net.godwand.api.client.GodWandClientApi.EntityCastState;
import net.minecraft.client.player.AbstractClientPlayer;

import java.util.function.Function;

/** Lets the existing player model show the cast while a CEM pack would otherwise replace it. */
public final class EmfCompat {
    private static final Integration MOD = Integration.EMF;

    private EmfCompat() {}

    public static boolean usesNativePose(EntityCastState cast) {
        return ClientCompat.enabled(MOD) && EmfCastPose.requiresCastModel(cast);
    }

    public static void install() throws ReflectiveOperationException {
        // The public EMF API has the same erased signature across all three loaders.
        Class<?> api = Class.forName("traben.entity_model_features.EMFAnimationApi");
        var forceVanilla = api.getMethod("registerVanillaModelCondition", Function.class);
        var pauseAnimations = api.getMethod("registerPauseCondition", Function.class);
        Function<Object, Boolean> casting = entity -> ClientCompat.enabled(MOD)
                && entity instanceof AbstractClientPlayer player
                && usesNativePose(GodWandClientApi.getEntityCastState(player, 0f));

        // A custom player rig can have its own joints. Pausing its animation alone leaves that rig in place.
        if (!Boolean.TRUE.equals(forceVanilla.invoke(null, casting))
                || !Boolean.TRUE.equals(pauseAnimations.invoke(null, casting))) {
            throw new IllegalStateException("EMF rejected the God Wand cast conditions");
        }
    }
}
