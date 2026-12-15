package net.godwand.animationcompat.mixin.ysm;

import com.mojang.blaze3d.vertex.PoseStack;
import net.godwand.animationcompat.compat.ysm.YsmCompat;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.elfmcys.yesstevemodel.o000oOO0000oOOOOo0O0oooO", remap = false)
abstract class YsmHeldItemMixin {
    @Inject(method = "oOo0OO0O0o000OO0O000oo0o(Lcom/elfmcys/yesstevemodel/o0ooO0ooO00oo0o00Oo00000;"
            + "Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;"
            + "Lnet/minecraft/world/item/ItemDisplayContext;Lnet/minecraft/world/entity/HumanoidArm;"
            + "Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("HEAD"), cancellable = true, require = 0)
    private void godwand$hideHeldWand(@Coerce Object geometry, LivingEntity entity, ItemStack item,
                                      ItemDisplayContext display, HumanoidArm arm, PoseStack stack,
                                      MultiBufferSource buffers, int light, CallbackInfo callback) {
        if (YsmCompat.hideHeldWand(entity, item)) callback.cancel();
    }
}
