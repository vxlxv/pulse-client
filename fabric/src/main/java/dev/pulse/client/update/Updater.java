package dev.pulse.client.update;

import com.google.gson.JsonParser;
import dev.pulse.client.PulseClient;
import dev.pulse.client.service.Tasks;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.DigestInputStream;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;

/** Looks for a newer client once per start, downloads it in the background and installs it when the game closes. */
public final class Updater {
    private static final Logger LOG = LogManager.getLogger("Pulse/Updates");
    private static final String LATEST = "https://api.github.com/repos/vxlxv/pulse-client/releases/latest";
    private static final int TIMEOUT_MS = 15_000;

    private final Path folder;
    private final File installed;
    private volatile Path ready;
    private volatile String readyVersion;

    /** @param installed the JAR this client was loaded from */
    public Updater(Path folder, File installed) {
        this.folder = folder;
        this.installed = installed;
    }

    public void start() {
        // In the development client the mod is a folder of classes.
        if (!installed.isFile() || !installed.getName().endsWith(".jar")) return;
        Tasks.network().execute(() -> {
            try {
                check();
            } catch (IOException | GeneralSecurityException | RuntimeException e) {
                LOG.warn("Could not look for an update: {}", e.toString());
            }
        });
    }

    private void check() throws IOException, GeneralSecurityException {
        Release release;
        try (Reader reader = new InputStreamReader(open(LATEST), StandardCharsets.UTF_8)) {
            release = Release.parse(JsonParser.parseReader(reader).getAsJsonObject());
        }
        Path file = release == null ? null : folder.resolve("pulse-client-" + release.version + ".jar");
        removeOthers(file);
        if (release == null || !release.isNewerThan(PulseClient.version())) return;
        if (!Files.exists(file) || !release.sha256.equals(sha256(Files.newInputStream(file), null))) {
            Path part = folder.resolve("download.part");
            if (!release.sha256.equals(sha256(open(release.url), part))) {
                Files.deleteIfExists(part);
                throw new IOException("Wrong checksum");
            }
            Files.move(part, file, StandardCopyOption.REPLACE_EXISTING);
        }
        readyVersion = release.version;
        ready = file;
        LOG.info("Version {} will be installed when the game closes", release.version);
        Tasks.onMainThread(() -> PulseClient.notifications().info("refresh-cw", "Update " + release.version + " is ready", "Installed when you close the game"));
    }

    /** Earlier downloads could not be deleted while they were installing themselves. */
    private void removeOthers(Path keep) throws IOException {
        Files.createDirectories(folder);
        File[] files = folder.toFile().listFiles((dir, name) -> name.endsWith(".jar"));
        if (files != null) for (File file : files) if (!file.toPath().equals(keep) && !file.delete()) LOG.info("{} is still in use", file.getName());
    }

    private static InputStream open(String url) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        connection.setConnectTimeout(TIMEOUT_MS);
        connection.setReadTimeout(TIMEOUT_MS);
        connection.setRequestProperty("User-Agent", "PulseClient");
        if (connection.getResponseCode() != 200) throw new IOException("HTTP " + connection.getResponseCode());
        return connection.getInputStream();
    }

    /** Reads everything, optionally into a file, and returns the checksum. */
    static String sha256(InputStream in, Path copyTo) throws IOException, GeneralSecurityException {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        try (InputStream source = new DigestInputStream(in, digest)) {
            if (copyTo != null) {
                Files.copy(source, copyTo, StandardCopyOption.REPLACE_EXISTING);
            } else {
                byte[] buffer = new byte[8192];
                while (source.read(buffer) >= 0) { }
            }
        }
        StringBuilder hex = new StringBuilder();
        for (byte b : digest.digest()) hex.append(String.format("%02x", b));
        return hex.toString();
    }

    /** Called while the game closes. */
    public void installOnExit() {
        if (ready == null || !PulseClient.settings().autoUpdate.on()) return;
        try {
            String java = System.getProperty("java.home") + File.separator + "bin" + File.separator + (File.separatorChar == '\\' ? "javaw.exe" : "java");
            new ProcessBuilder(java, "-cp", ready.toString(), Installer.class.getName(), ready.toString(), installed.getAbsolutePath(), readyVersion).start();
        } catch (IOException e) {
            LOG.warn("Could not install the update", e);
        }
    }
}
