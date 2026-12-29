package dev.pulse.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

import dev.pulse.client.service.Tasks;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** Crash-safe JSON storage: writes go through a temp file, and unreadable files are kept as .broken instead of lost. */
public final class JsonFiles {
    private static final Logger LOG = LogManager.getLogger("Pulse/Config");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    private JsonFiles() { }

    /** Returns null when the file is missing or was unreadable (and has been set aside). */
    public static JsonObject read(Path file) {
        if (!Files.exists(file)) return null;
        try {
            JsonElement parsed = new JsonParser().parse(new String(Files.readAllBytes(file), StandardCharsets.UTF_8));
            if (parsed.isJsonObject()) return parsed.getAsJsonObject();
            LOG.warn("{} does not contain a JSON object", file);
        } catch (IOException | JsonParseException e) {
            LOG.warn("Could not read {}: {}", file, e.toString());
        }
        try {
            Files.move(file, file.resolveSibling(file.getFileName() + ".broken"), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            LOG.warn("Could not set aside {}: {}", file, e.toString());
        }
        return null;
    }

    public static String render(JsonObject json) { return GSON.toJson(json); }

    /** Saves on the IO thread. The object is rendered right away, so it may change afterwards. */
    public static void writeLater(Path file, JsonObject json) {
        String content = render(json);
        Tasks.io().execute(() -> {
            try {
                write(file, content);
            } catch (IOException e) {
                LOG.error("Could not save {}", file, e);
            }
        });
    }

    public static void write(Path file, String content) throws IOException {
        Files.createDirectories(file.getParent());
        Path temp = file.resolveSibling(file.getFileName() + ".tmp");
        Files.write(temp, content.getBytes(StandardCharsets.UTF_8));
        try {
            Files.move(temp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
