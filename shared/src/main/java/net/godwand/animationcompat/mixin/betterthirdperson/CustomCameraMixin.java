package net.godwand.animationcompat.mixin.betterthirdperson;

import net.godwand.animationcompat.ClientCompat;
import net.godwand.animationcompat.Integration;
import net.godwand.api.client.GodWandClientApi;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Pseudo
@Mixin(targets = "io.socol.betterthirdperson.api.CustomCamera", remap = false)
abstract class CustomCameraMixin {
    @ModifyConstant(method = {"setup", "handleMovementInputs"},
            constant = @Constant(longValue = 0L, ordinal = 0), require = 0)
    private long godwandCompat$alignAim(long idleAimTicks) {
        if (ClientCompat.enabled(Integration.BETTER_THIRD_PERSON) && !GodWandClientApi.isCameraHijacked()
                && GodWandClientApi.isThirdPersonAimActive()) {
            return -1L;
        }
        return idleAimTicks;
    }
}
