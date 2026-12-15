package net.godwand.animationcompat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.Map;
import java.util.Properties;

public final class ClientConfig {
    static final String YSM_CUSTOM_ARMS = "ysm_custom_arms";
    private static final String HEADER = "God Wand Animation & Camera Compat. Restart Minecraft after editing.";
    private final Properties properties;

    private ClientConfig(Properties properties) {
        this.properties = properties;
    }

    static ClientConfig defaults() {
        return new ClientConfig(new Properties());
    }

    static Path path(Path configDir) {
        return configDir.resolve(ClientCompat.MOD_ID + "-client.properties");
    }

    static ClientConfig load(Path file) throws IOException {
        if (Files.notExists(file)) {
            Files.createDirectories(file.toAbsolutePath().getParent());
            StringBuilder text = new StringBuilder("# ").append(HEADER).append('\n');
            for (Integration integration : Integration.values()) {
                text.append(integration.id()).append("=true\n");
            }
            Files.writeString(file, text, StandardOpenOption.CREATE_NEW);
            return defaults();
        }
        return new ClientConfig(read(file));
    }

    static ClientConfig save(Path file, Map<String, Boolean> changes) throws IOException {
        Properties properties = Files.notExists(file) ? new Properties() : read(file);
        changes.forEach((key, enabled) -> properties.setProperty(key, enabled.toString()));

        Path directory = Files.createDirectories(file.toAbsolutePath().getParent());
        Path temporary = Files.createTempFile(directory, ClientCompat.MOD_ID, ".tmp");
        try {
            try (var writer = Files.newBufferedWriter(temporary)) {
                properties.store(writer, HEADER);
            }
            try {
                Files.move(temporary, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
        return new ClientConfig(properties);
    }

    private static Properties read(Path file) throws IOException {
        Properties properties = new Properties();
        try (var reader = Files.newBufferedReader(file)) {
            properties.load(reader);
        }
        return properties;
    }

    boolean enabled(Integration integration) {
        return enabled(integration.id());
    }

    boolean enabled(String key) {
        return !"false".equalsIgnoreCase(properties.getProperty(key, "true").trim());
    }

    public boolean ysmCustomArmsEnabled() {
        return enabled(YSM_CUSTOM_ARMS);
    }
}
