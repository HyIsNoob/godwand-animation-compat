package net.godwand.animationcompat;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.LoadingModList;

public final class Platform {
    private Platform() {}

    public static boolean clientModDiscovered(String modId) {
        var mods = LoadingModList.get();
        return FMLEnvironment.dist.isClient() && mods != null && mods.getModFileById(modId) != null;
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(ClientCompat.MOD_ID, path);
    }

    public static ItemStack selectedInventoryStack(Inventory inventory) {
        return inventory.getSelected();
    }

}
