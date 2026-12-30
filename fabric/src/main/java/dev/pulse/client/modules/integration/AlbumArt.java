package dev.pulse.client.modules.integration;

import dev.pulse.client.render.Textures;
import dev.pulse.client.service.Tasks;
import net.minecraft.client.renderer.texture.DynamicTexture;
import org.apache.logging.log4j.LogManager;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import javax.imageio.ImageIO;

/** Holds the texture of one remote picture at a time. Main thread only. */
final class AlbumArt {
    private static final int MAX_BYTES = 2 * 1024 * 1024;
    private static final int MAX_SIZE = 1024;

    private String wanted = "";
    private DynamicTexture texture;

    /** Texture of the picture, or null while loading or without one. */
    DynamicTexture texture(String url) {
        if (!url.equals(wanted)) {
            clear();
            wanted = url;
            if (url.startsWith("https://")) load(url);
        }
        return texture;
    }

    void clear() {
        wanted = "";
        if (texture != null) texture.close();
        texture = null;
    }

    private void load(String url) {
        Tasks.network().execute(() -> {
            try {
                BufferedImage image = download(url);
                Tasks.onMainThread(() -> {
                    if (url.equals(wanted) && texture == null) texture = Textures.of("pulse album art", image);
                });
            } catch (IOException | RuntimeException e) {
                LogManager.getLogger("Pulse/Spotify").debug("No album art: {}", e.toString());
            }
        });
    }

    private static BufferedImage download(String url) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        try {
            connection.setConnectTimeout(8000);
            connection.setReadTimeout(8000);
            connection.setInstanceFollowRedirects(false);
            BufferedImage image = ImageIO.read(new ByteArrayInputStream(SpotifyApi.read(connection.getInputStream(), MAX_BYTES)));
            if (image == null || image.getWidth() > MAX_SIZE || image.getHeight() > MAX_SIZE) throw new IOException("Unusable picture");
            return image;
        } finally {
            connection.disconnect();
        }
    }
}
