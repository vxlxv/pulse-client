package dev.pulse.client.modules.integration;

import org.apache.logging.log4j.LogManager;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;


/** Keeps the Spotify refresh token between sessions, encrypted for this Windows user. Never stores it in plain text. */
class TokenStore {
    private final Path file;

    TokenStore(Path file) { this.file = file; }

    /** Returns null when there is none. */
    String load() {
        if (!Files.exists(file)) return null;
        try {
            byte[] plain = DataProtection.decrypt(Files.readAllBytes(file));
            return plain == null ? null : new String(plain, StandardCharsets.UTF_8);
        } catch (IOException e) {
            warn(e);
            return null;
        }
    }

    /** Returns false when the token could not be stored securely and therefore lasts only until the game closes. */
    boolean save(String token) {
        byte[] encrypted = DataProtection.encrypt(token.getBytes(StandardCharsets.UTF_8));
        if (encrypted == null) return false;
        try {
            Files.createDirectories(file.getParent());
            Path temp = file.resolveSibling(file.getFileName() + ".tmp");
            Files.write(temp, encrypted);
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
            return true;
        } catch (IOException e) {
            warn(e);
            return false;
        }
    }

    void clear() {
        try {
            Files.deleteIfExists(file);
        } catch (IOException e) {
            warn(e);
        }
    }

    private static void warn(IOException e) { LogManager.getLogger("Pulse/Spotify").warn("Could not access the saved sign-in: {}", e.toString()); }
}
