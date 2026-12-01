package net.godwand.animationcompat.mixin.betterthirdperson;

import net.godwand.animationcompat.ClientCompat;
import net.godwand.animationcompat.Integration;
import net.godwand.api.client.GodWandClientApi;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "io.socol.betterthirdperson.api.CustomCameraManager", remap = false)
abstract class CameraManagerMixin {
    @Inject(method = {"hasCustomCamera", "mustHaveCustomCamera"}, at = @At("HEAD"), cancellable = true, require = 0)
    private void godwandCompat$yieldCamera(CallbackInfoReturnable<Boolean> result) {
        if (ClientCompat.enabled(Integration.BETTER_THIRD_PERSON) && GodWandClientApi.isCameraHijacked()) {
            result.setReturnValue(false);
        }
    }
}
