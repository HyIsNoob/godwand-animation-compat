package net.godwand.animationcompat.compat.firstperson;

import dev.tr7zw.firstperson.api.ActivationHandler;
import dev.tr7zw.firstperson.api.FirstPersonAPI;
import net.godwand.animationcompat.ClientCompat;
import net.godwand.animationcompat.Integration;
import net.godwand.api.client.GodWandClientApi;

public final class FirstPersonCompat {
    private FirstPersonCompat() {}

    public static void install() {
        FirstPersonAPI.registerPlayerHandler((ActivationHandler) () -> ClientCompat.enabled(Integration.FIRST_PERSON)
                && GodWandClientApi.shouldHideFirstPersonBody());
    }
}
