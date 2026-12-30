package dev.pulse.client.modules.hosting;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Properties;

/** Changes single values in server.properties and keeps everything the player wrote there by hand. */
final class ServerProperties {
    private ServerProperties() { }

    static void update(Path file, Map<String, String> values) throws IOException {
        Properties properties = new Properties();
        if (Files.exists(file)) {
            try (InputStream in = Files.newInputStream(file)) {
                properties.load(in);
            } catch (IllegalArgumentException e) {
                throw new IOException("server.properties is damaged", e);
            }
        }
        properties.putAll(values);
        Files.createDirectories(file.getParent());
        try (OutputStream out = Files.newOutputStream(file)) {
            properties.store(out, "Minecraft server properties");
        }
    }

    static boolean eulaAccepted(Path folder) {
        Path file = folder.resolve("eula.txt");
        if (!Files.exists(file)) return false;
        Properties properties = new Properties();
        try (InputStream in = Files.newInputStream(file)) {
            properties.load(in);
        } catch (IOException | IllegalArgumentException e) {
            return false;
        }
        return "true".equalsIgnoreCase(properties.getProperty("eula"));
    }
}
