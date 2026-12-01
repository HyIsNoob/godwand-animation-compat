package net.godwand.animationcompat;

import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLLoader;

public final class Platform {
    private Platform() {}

    public static boolean clientModDiscovered(String modId) {
        // Only these optional mixins are packaged for 26.3.
        if (!modId.equals("bettercombat") && !modId.equals("shouldersurfing")) return false;
        var mods = FMLLoader.getCurrent().getLoadingModList();
        return FMLEnvironment.getDist().isClient() && mods != null && mods.getModFileById(modId) != null;
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(ClientCompat.MOD_ID, path);
    }

    public static ItemStack selectedInventoryStack(Inventory inventory) {
        return inventory.getSelectedItem();
    }
}
