package net.godwand.animationcompat.mixin.bettercombat;

import net.godwand.animationcompat.ClientCompat;
import net.godwand.animationcompat.Integration;
import net.godwand.animationcompat.Platform;
import net.godwand.api.GodWandApi;
import net.godwand.api.GodWandSkill;
import net.godwand.api.client.GodWandClientApi;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "net.bettercombat.logic.WeaponRegistry", remap = false)
abstract class WeaponRegistryMixin {
    @Unique
    private static boolean godwandCompat$checkingCast;

    @Inject(method = "getAttributes(Lnet/minecraft/world/item/ItemStack;)Lnet/bettercombat/api/WeaponAttributes;",
            at = @At("HEAD"), cancellable = true, require = 0)
    private static void godwandCompat$yieldCastInput(ItemStack stack, CallbackInfoReturnable<Object> result) {
        if (!ClientCompat.enabled(Integration.BETTER_COMBAT) || stack == null || stack.isEmpty()) return;
        Minecraft client = Minecraft.getInstance();
        if (client == null || !client.isSameThread() || client.player == null) return;
        if (godwandCompat$checkingCast) return;
        var inventory = client.player.getInventory();
        boolean mainHand = stack == Platform.selectedInventoryStack(inventory);
        if (!mainHand && stack != inventory.getItem(Inventory.SLOT_OFFHAND)) return;

        // Better Combat falls through to God Wand's normal click handlers without weapon attributes.
        if (mainHand && GodWandApi.isGodWand(stack)) {
            var skill = GodWandApi.getSkill(stack);
            if (skill == GodWandSkill.PURPLE || skill == GodWandSkill.BLOCK_DOMINION) {
                result.setReturnValue(null);
                return;
            }
        }
        // God Wand reads the held stacks, which can re-enter Better Combat's registry.
        godwandCompat$checkingCast = true;
        try {
            if (GodWandClientApi.getLocalPlayerCastState(0).casting()) result.setReturnValue(null);
        } finally {
            godwandCompat$checkingCast = false;
        }
    }
}
