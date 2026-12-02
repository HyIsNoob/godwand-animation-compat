package net.godwand.animationcompat.mixin.ysm;

import com.mojang.blaze3d.vertex.PoseStack;
import net.godwand.animationcompat.compat.ysm.YsmCompat;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.elfmcys.yesstevemodel.OO0OOoo0ooooOoO0O0o00Ooo", remap = false)
abstract class YsmBuiltinPoseMixin {
    @Inject(method = "oOo0OO0O0o000OO0O000oo0o(Lcom/elfmcys/yesstevemodel/O0OOoooOOoOo0O00O0oOoo0O;"
            + "Lnet/minecraft/resources/ResourceLocation;FFLcom/mojang/blaze3d/vertex/PoseStack;"
            + "Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At(value = "INVOKE", shift = At.Shift.AFTER,
                    target = "Lcom/elfmcys/yesstevemodel/O0OOoooOOoOo0O00O0oOoo0O;"
                            + "oOoo00O0o0oO0o0oO00OO0O0(F)Lcom/elfmcys/yesstevemodel/Oo0Oo0O0OoOoO0oooO00O0o0;"),
            require = 0)
    private void godwand$animateDefaultModel(@Coerce Object context, ResourceLocation texture, float yaw,
                                            float partialTick, PoseStack stack, MultiBufferSource buffers,
                                            int light, CallbackInfo callback) {
        YsmCompat.applyBuiltinPose(context, partialTick);
    }

    @Inject(method = "oOo0OO0O0o000OO0O000oo0o(Lcom/elfmcys/yesstevemodel/O0OOoooOOoOo0O00O0oOoo0O;"
            + "Lnet/minecraft/resources/ResourceLocation;FFLcom/mojang/blaze3d/vertex/PoseStack;"
            + "Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At("RETURN"), require = 0)
    private void godwand$restoreDefaultModel(@Coerce Object context, ResourceLocation texture, float yaw,
                                            float partialTick, PoseStack stack, MultiBufferSource buffers,
                                            int light, CallbackInfo callback) {
        YsmCompat.restoreBuiltinPose(context);
    }
}
