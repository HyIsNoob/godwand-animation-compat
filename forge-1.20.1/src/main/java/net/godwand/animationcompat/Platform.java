package net.godwand.animationcompat;

import net.godwand.api.client.GodWandClientApi;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.LoadingModList;
import yesman.epicfight.api.client.event.EpicFightClientHooks;

public final class Platform {
    private Platform() {}

    public static boolean clientModDiscovered(String modId) {
        var mods = LoadingModList.get();
        return FMLEnvironment.dist.isClient() && mods != null && mods.getModFileById(modId) != null;
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(ClientCompat.MOD_ID, path);
    }

    public static ItemStack selectedInventoryStack(Inventory inventory) {
        return inventory.getSelected();
    }

    public static void installEpicCamera() {
        EpicFightClientHooks.Camera.BUILD_TRANSFORM_PRE.registerEvent(event -> {
            if (ClientCompat.enabled(Integration.EPIC_FIGHT) && GodWandClientApi.isCameraHijacked()) event.cancel();
        });
    }
}
