package net.godwand.animationcompat;

import net.godwand.api.GodWandApi;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

final class ClientConfigMenu {
    private final Path file;
    private final Map<String, Component> options = new LinkedHashMap<>();
    private final Map<String, Boolean> changes = new LinkedHashMap<>();
    private ClientConfig config;

    private ClientConfigMenu(Path file, ClientConfig config, boolean newerAnimations) {
        this.file = file;
        this.config = config;
        if (!newerAnimations) add(Integration.BETTER_THIRD_PERSON, "Better Third Person");
        add(Integration.SHOULDER_SURFING, "Shoulder Surfing");
        add(Integration.FIRST_PERSON, "First-person Model");
        add(Integration.PUNCHY, "Punchy!");
        add(Integration.EMF, "Entity Model Features");
        add(Integration.BETTER_COMBAT, "Better Combat");
        if (newerAnimations) {
            add(Integration.PLAYER_ANIMATION_LIBRARY, "Player Animation Library");
        } else {
            add(Integration.PLAYER_ANIMATOR, "playerAnimator");
            add(Integration.YSM, "Yes Steve Model");
            options.put(ClientConfig.YSM_CUSTOM_ARMS, Component.translatable("gui.godwand_anim_compat.ysm_custom_arms"));
        }
    }

    private void add(Integration integration, String label) {
        options.put(integration.id(), Component.literal(label));
    }

    static void register(Path configDir, ClientConfig config, boolean newerAnimations) {
        // The minimum supported God Wand JAR predates the menu API. Resolve its public types at runtime.
        try {
            if (GodWandApi.class.getField("API_VERSION").getInt(null) < 2) return;
            Class<?> api = Class.forName("net.godwand.api.client.GodWandConfigApi");
            Class<?> provider = Class.forName(api.getName() + "$AddonConfigProvider");
            Class<?> builder = Class.forName(api.getName() + "$Builder");
            Method register = api.getMethod("register", provider);
            Method section = builder.getMethod("section", Component.class);
            Method toggle = builder.getMethod("toggle", Component.class, BooleanSupplier.class,
                    Consumer.class, boolean.class, boolean.class);

            var menu = new ClientConfigMenu(ClientConfig.path(configDir), config, newerAnimations);
            Object entry = Proxy.newProxyInstance(provider.getClassLoader(), new Class<?>[]{provider},
                    (proxy, method, args) -> switch (method.getName()) {
                        case "id", "toString" -> ClientCompat.MOD_ID;
                        case "title" -> Component.literal("God Wand: Animation & Camera Compat");
                        case "build" -> {
                            menu.build(args[0], section, toggle);
                            yield null;
                        }
                        case "onSave" -> {
                            menu.save();
                            yield null;
                        }
                        case "onReset" -> {
                            menu.options.keySet().forEach(key -> menu.changes.put(key, true));
                            yield null;
                        }
                        case "equals" -> proxy == args[0];
                        case "hashCode" -> System.identityHashCode(proxy);
                        default -> throw new UnsupportedOperationException(method.getName());
                    });
            register.invoke(null, entry);
        } catch (ClassNotFoundException | NoSuchFieldException ignored) {
            // Older God Wand builds still use the properties file.
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            ClientCompat.LOGGER.warn("Could not register the God Wand Animation & Camera Compat settings menu", e);
        }
    }

    private void build(Object builder, Method section, Method toggle) {
        try {
            section.invoke(builder, Component.translatable("gui.godwand_anim_compat.restart"));
            for (var option : options.entrySet()) {
                String key = option.getKey();
                BooleanSupplier getter = () -> changes.getOrDefault(key, config.enabled(key));
                Consumer<Boolean> setter = enabled -> changes.put(key, enabled);
                toggle.invoke(builder, option.getValue(), getter, setter, false, false);
            }
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            ClientCompat.LOGGER.warn("Could not build the God Wand Animation & Camera Compat settings menu", e);
        }
    }

    private void save() {
        if (changes.isEmpty()) return;
        try {
            config = ClientConfig.save(file, changes);
            changes.clear();
        } catch (IOException | IllegalArgumentException e) {
            ClientCompat.LOGGER.warn("Could not save God Wand Animation & Camera Compat settings", e);
        }
    }
}
