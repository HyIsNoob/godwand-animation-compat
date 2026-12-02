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
@Mixin(targets = "com.elfmcys.yesstevemodel.OOoo0o0oO000ooO0Oo00OoOo", remap = false)
abstract class YsmBuiltinPoseMixin {
    @Inject(method = "Oo0Oo0o00O00Oo0OOoOOoooo(Lcom/elfmcys/yesstevemodel/o0O0oOooOo0OoOo0oOo00O00;"
            + "Lnet/minecraft/resources/ResourceLocation;FFLcom/mojang/blaze3d/vertex/PoseStack;"
            + "Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At(value = "INVOKE", shift = At.Shift.AFTER,
                    target = "Lcom/elfmcys/yesstevemodel/o0O0oOooOo0OoOo0oOo00O00;"
                            + "o0OOooo0o0OO00OoOOOo0o0O(F)Lcom/elfmcys/yesstevemodel/OO00O0o0OooOOOo00OO00o00;"),
            require = 0)
    private void godwand$animateDefaultModel(@Coerce Object context, ResourceLocation texture, float yaw,
                                            float partialTick, PoseStack stack, MultiBufferSource buffers,
                                            int light, CallbackInfo callback) {
        YsmCompat.applyBuiltinPose(context, partialTick);
    }

    @Inject(method = "Oo0Oo0o00O00Oo0OOoOOoooo(Lcom/elfmcys/yesstevemodel/o0O0oOooOo0OoOo0oOo00O00;"
            + "Lnet/minecraft/resources/ResourceLocation;FFLcom/mojang/blaze3d/vertex/PoseStack;"
            + "Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At("RETURN"), require = 0)
    private void godwand$restoreDefaultModel(@Coerce Object context, ResourceLocation texture, float yaw,
                                            float partialTick, PoseStack stack, MultiBufferSource buffers,
                                            int light, CallbackInfo callback) {
        YsmCompat.restoreBuiltinPose(context);
    }
}
