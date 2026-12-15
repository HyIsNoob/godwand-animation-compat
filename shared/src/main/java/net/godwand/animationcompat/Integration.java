package net.godwand.animationcompat;

import java.util.function.Predicate;

public enum Integration {
    BETTER_THIRD_PERSON("betterthirdperson"),
    SHOULDER_SURFING("shouldersurfing"),
    FIRST_PERSON("firstperson", "firstpersonmod"),
    YSM("yes_steve_model"),
    EMF("entity_model_features"),
    PLAYER_ANIMATOR("playeranimator"),
    BETTER_COMBAT("bettercombat"),
    PLAYER_ANIMATION_LIBRARY("player_animation_library"),
    PUNCHY("punchy");

    private final String[] modIds;

    Integration(String... modIds) {
        this.modIds = modIds;
    }

    public String id() {
        return modIds[0];
    }

    public boolean active(ClientConfig config, Predicate<String> isLoaded) {
        if (!config.enabled(this)) return false;
        for (String modId : modIds) {
            if (isLoaded.test(modId)) return true;
        }
        return false;
    }
}
