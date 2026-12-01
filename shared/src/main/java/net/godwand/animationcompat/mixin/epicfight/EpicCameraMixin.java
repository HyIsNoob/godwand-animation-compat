package net.godwand.animationcompat.mixin.epicfight;

import net.godwand.animationcompat.ClientCompat;
import net.godwand.animationcompat.Integration;
import net.godwand.api.client.GodWandClientApi;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "yesman.epicfight.api.client.camera.EpicFightCameraAPI", remap = false)
abstract class EpicCameraMixin {
    @Inject(method = {"isTPSMode", "turnCamera", "isLockingOnTarget"}, at = @At("HEAD"),
            cancellable = true, require = 0)
    private void godwandCompat$yieldCamera(CallbackInfoReturnable<Boolean> result) {
        if (ClientCompat.enabled(Integration.EPIC_FIGHT) && GodWandClientApi.isCameraHijacked()) {
            result.setReturnValue(false);
        }
    }

    @Inject(method = "setLockOn", at = @At("HEAD"), cancellable = true, require = 0)
    private void godwandCompat$blockLockOn(boolean lock, CallbackInfo ci) {
        if (lock && ClientCompat.enabled(Integration.EPIC_FIGHT) && GodWandClientApi.isCameraHijacked()) ci.cancel();
    }
}
