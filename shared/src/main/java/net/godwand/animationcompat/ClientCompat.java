package net.godwand.animationcompat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.function.Predicate;

public final class ClientCompat {
    public static final String MOD_ID = "godwand_anim_compat";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private static volatile EnumSet<Integration> active = EnumSet.noneOf(Integration.class);
    private static final List<FrameHook> frameHooks = new ArrayList<>();

    private ClientCompat() {}

    public static ClientConfig configure(Path configDir, Predicate<String> isLoaded) {
        ClientConfig config;
        try {
            config = ClientConfig.load(ClientConfig.path(configDir));
        } catch (IOException | IllegalArgumentException e) {
            LOGGER.warn("Could not load God Wand Animation & Camera Compat client config. Using defaults.", e);
            config = ClientConfig.defaults();
        }
        EnumSet<Integration> enabled = EnumSet.noneOf(Integration.class);
        for (Integration integration : Integration.values()) {
            if (integration.active(config, isLoaded)) enabled.add(integration);
        }
        active = enabled;
        return config;
    }

    public static boolean enabled(Integration integration) {
        return active.contains(integration);
    }

    public static void install(Integration integration, Installer install) {
        if (!enabled(integration)) return;
        try {
            install.run();
            LOGGER.info("God Wand compatibility enabled for {}", integration.id());
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            disable(integration, e);
        }
    }

    public static void disable(Integration integration, Throwable failure) {
        if (!enabled(integration)) return;
        EnumSet<Integration> enabled = active.clone();
        enabled.remove(integration);
        active = enabled;
        LOGGER.warn("God Wand compatibility disabled for {} because its hook failed", integration.id(), failure);
    }

    public static void addFrameHook(Integration integration, PlayerFrame callback) {
        frameHooks.add(new FrameHook(integration, callback));
    }

    public static void frame(float partialTick) {
        if (frameHooks.isEmpty()) return;
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        for (FrameHook hook : frameHooks) {
            if (!enabled(hook.integration())) continue;
            try {
                for (AbstractClientPlayer player : level.players()) {
                    hook.callback().update(player, partialTick);
                }
            } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
                disable(hook.integration(), e);
            }
        }
    }

    @FunctionalInterface
    public interface Installer {
        void run() throws ReflectiveOperationException;
    }

    @FunctionalInterface
    public interface PlayerFrame {
        void update(AbstractClientPlayer player, float partialTick) throws ReflectiveOperationException;
    }

    private record FrameHook(Integration integration, PlayerFrame callback) {}
}
