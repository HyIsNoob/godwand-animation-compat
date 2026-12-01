package net.godwand.animationcompat.mixin.shouldersurfing;

import net.godwand.animationcompat.ClientCompat;
import net.godwand.animationcompat.Integration;
import net.godwand.api.client.GodWandClientApi;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.github.exopandora.shouldersurfing.client.ShoulderSurfing", remap = false)
abstract class ShoulderSurfingMixin {
    @Inject(method = {"isShoulderSurfing", "isLookFollowingCrosshairTarget", "isTemporaryFirstPerson"}, at = @At("HEAD"),
            cancellable = true, require = 0)
    private void godwandCompat$yieldCamera(CallbackInfoReturnable<Boolean> result) {
        if (ClientCompat.enabled(Integration.SHOULDER_SURFING) && GodWandClientApi.isCameraHijacked()) {
            result.setReturnValue(false);
        }
    }
}
