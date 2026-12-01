package net.godwand.animationcompat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.EnumSet;
import java.util.Properties;

public final class ClientConfig {
    private final EnumSet<Integration> disabled;

    private ClientConfig(EnumSet<Integration> disabled) {
        this.disabled = disabled;
    }

    static ClientConfig defaults() {
        return new ClientConfig(EnumSet.noneOf(Integration.class));
    }

    static ClientConfig load(Path file) throws IOException {
        if (Files.notExists(file)) {
            Files.createDirectories(file.toAbsolutePath().getParent());
            StringBuilder text = new StringBuilder("# God Wand Animation & Camera Compat. Restart Minecraft after editing.\n");
            for (Integration integration : Integration.values()) {
                text.append(integration.id()).append("=true\n");
            }
            Files.writeString(file, text, StandardOpenOption.CREATE_NEW);
            return defaults();
        }
        Properties properties = new Properties();
        try (var reader = Files.newBufferedReader(file)) {
            properties.load(reader);
        }
        EnumSet<Integration> disabled = EnumSet.noneOf(Integration.class);
        for (Integration integration : Integration.values()) {
            if ("false".equalsIgnoreCase(properties.getProperty(integration.id(), "true").trim())) {
                disabled.add(integration);
            }
        }
        return new ClientConfig(disabled);
    }

    boolean enabled(Integration integration) {
        return !disabled.contains(integration);
    }
}
