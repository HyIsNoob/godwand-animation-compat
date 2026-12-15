package net.godwand.animationcompat.compat.punchy;

import net.godwand.animationcompat.ClientCompat;
import net.godwand.animationcompat.Integration;
import net.godwand.api.GodWandApi;
import net.minecraft.world.item.ItemStack;

import java.util.function.Predicate;

/** Punchy draws every held item in its own first-person pose; hand the God Wand back so its own staff pose and cast motions stay. */
public final class PunchyCompat {
    private PunchyCompat() {}

    public static void install() throws ReflectiveOperationException {
        // Reflection keeps Punchy out of the build; the call has the same signature on Forge and NeoForge.
        Predicate<Object> wand = stack -> ClientCompat.enabled(Integration.PUNCHY)
                && stack instanceof ItemStack item && GodWandApi.isGodWand(item);
        Class.forName("punchy.api.PunchyApi")
                .getMethod("leaveItemsToMinecraft", String.class, Predicate.class)
                .invoke(null, ClientCompat.MOD_ID, wand);
    }
}
