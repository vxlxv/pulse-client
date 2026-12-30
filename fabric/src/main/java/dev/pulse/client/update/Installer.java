package dev.pulse.client.update;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

/**
 * Replaces the client JAR after the game has closed. Runs in a process of its own, started from the new JAR,
 * because Windows locks the old one while the game is running. Must not use anything outside the JDK.
 */
public final class Installer {
    private static final long PATIENCE_MS = 60_000;

    private Installer() { }

    /** Arguments: new JAR, installed JAR, version. */
    public static void main(String[] args) throws Exception { install(Paths.get(args[0]), Paths.get(args[1]), args[2], PATIENCE_MS); }

    static boolean install(Path update, Path installed, String version, long patience) throws IOException, InterruptedException {
        Path target = target(installed, version);
        // Forge only loads files that end in .jar, so an interrupted copy does no harm.
        Path part = installed.resolveSibling(target.getFileName() + ".part");
        Files.copy(update, part, StandardCopyOption.REPLACE_EXISTING);
        long end = System.currentTimeMillis() + patience;
        while (true) {
            try {
                Files.deleteIfExists(installed);
                break;
            } catch (IOException locked) {
                if (System.currentTimeMillis() > end) {
                    Files.deleteIfExists(part);
                    return false;
                }
                Thread.sleep(500);
            }
        }
        Files.move(part, target, StandardCopyOption.REPLACE_EXISTING);
        // The launcher remembers the installed version in this file.
        Path marker = installed.toAbsolutePath().getParent().resolveSibling("pulse-client.version");
        if (Files.exists(marker)) Files.write(marker, version.getBytes(StandardCharsets.UTF_8));
        return true;
    }

    /** Keeps the name, except for a version number in it. */
    static Path target(Path installed, String version) {
        return installed.resolveSibling(installed.getFileName().toString().replaceFirst("\\d+(\\.\\d+)+(?=\\.jar$)", version));
    }
}
