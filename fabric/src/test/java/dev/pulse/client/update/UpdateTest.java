package dev.pulse.client.update;

import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertNull;

class UpdateTest {
    private static Release release(String name, String digest, String url) {
        return Release.parse(JsonParser.parseString("{\"assets\":[{\"name\":\"" + name + "\",\"digest\":" + digest + ",\"browser_download_url\":\"" + url + "\"}]}").getAsJsonObject());
    }

    @Test void acceptsOnlyTheClientJarWithAChecksumFromGitHub() {
        String digest = "\"sha256:" + new String(new char[64]).replace('\0', 'a') + "\"";
        assertEquals("1.10.0", release("pulse-client-mc1.21.11-1.10.0.jar", digest, "https://github.com/x").version);
        assertNull(release("pulse-client-mc1.21.11-1.10.0.jar", "null", "https://github.com/x"));
        assertNull(release("PulseClientSetup.exe", digest, "https://github.com/x"));
        assertNull(release("pulse-client-mc1.21.11-1.10.0.jar", digest, "https://example.org/x"));
        Release found = release("pulse-client-mc1.21.11-1.10.0.jar", digest, "https://github.com/x");
        assertTrue(found.isNewerThan("1.9.9"));
        assertFalse(found.isNewerThan("1.10"));
        assertFalse(found.isNewerThan("dev"));
    }

    @Test void computesChecksums() throws Exception {
        assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad", Updater.sha256(new ByteArrayInputStream("abc".getBytes()), null));
    }

    @Test void replacesTheInstalledJar(@TempDir Path folder) throws Exception {
        Path mods = Files.createDirectory(folder.resolve("mods"));
        Path update = Files.write(folder.resolve("new.jar"), "new".getBytes());
        Path old = Files.write(mods.resolve("pulse-client-mc1.21.11-1.0.0.jar"), "old".getBytes());
        Path marker = Files.write(folder.resolve("pulse-client.version"), "1.0.0".getBytes());
        assertTrue(Installer.install(update, old, "1.1.0", 0));
        assertFalse(Files.exists(old));
        assertEquals("new", new String(Files.readAllBytes(mods.resolve("pulse-client-mc1.21.11-1.1.0.jar"))));
        assertEquals("1.1.0", new String(Files.readAllBytes(marker)));
        assertEquals("pulse-client.jar", Installer.target(mods.resolve("pulse-client.jar"), "1.1.0").getFileName().toString());
    }

    @Test void waitsWhileTheGameStillUsesTheJar(@TempDir Path folder) throws Exception {
        Path update = Files.write(folder.resolve("new.jar"), "new".getBytes());
        Path old = Files.write(folder.resolve("pulse-client.jar"), "old".getBytes());
        RandomAccessFile game = new RandomAccessFile(old.toFile(), "r");
        new Thread(() -> {
            try {
                Thread.sleep(700);
                game.close();
            } catch (Exception e) {
                throw new IllegalStateException(e);
            }
        }).start();
        assertTrue(Installer.install(update, old, "1.1.0", 5000));
        assertEquals("new", new String(Files.readAllBytes(old)));
    }
}
