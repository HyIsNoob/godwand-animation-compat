package net.godwand.animationcompat.mixin.epicfight;

import net.godwand.animationcompat.CastClips;
import net.godwand.animationcompat.ClientCompat;
import net.godwand.animationcompat.Integration;
import net.godwand.api.client.GodWandClientApi;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import yesman.epicfight.client.world.capabilites.entitypatch.player.AbstractClientPlayerPatch;

@Pseudo
@Mixin(targets = "yesman.epicfight.client.world.capabilites.entitypatch.player.AbstractClientPlayerPatch", remap = false)
abstract class EpicPlayerRenderMixin {
    @Inject(method = "overrideRender", at = @At("HEAD"), cancellable = true, require = 0)
    private void godwandCompat$useNativeFugaChargePose(CallbackInfoReturnable<Boolean> result) {
        if (!ClientCompat.enabled(Integration.EPIC_FIGHT)) return;
        var player = ((AbstractClientPlayerPatch<?>) (Object) this).getOriginal();
        if (CastClips.usesNativeFugaChargePose(GodWandClientApi.getEntityCastState(player, 0))) {
            result.setReturnValue(false);
        }
    }
}
