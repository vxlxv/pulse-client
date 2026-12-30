package dev.pulse.client.modules.gameplay;

import dev.pulse.client.render.Textures;
import dev.pulse.client.service.Tasks;
import net.minecraft.client.renderer.texture.DynamicTexture;
import org.apache.logging.log4j.LogManager;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.imageio.ImageReadParam;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

/** Loads small versions of image files in the background and owns their textures. */
final class Thumbnails {
    private static final int TARGET_WIDTH = 320;
    private static final int LIMIT = 60;

    private static final class Entry {
        DynamicTexture texture;
        float aspect = 16 / 9f;
        long lastUsed;
    }

    private final Map<File, Entry> entries = new HashMap<>();
    /** Increased on close, so results that arrive late are dropped. */
    private volatile int generation;

    /** The texture, or null while loading or if the file is not a readable image. */
    DynamicTexture texture(File file) {
        Entry entry = entries.get(file);
        if (entry == null) {
            entry = new Entry();
            entries.put(file, entry);
            load(file, entry, generation);
        }
        entry.lastUsed = System.nanoTime();
        return entry.texture;
    }

    /** Width divided by height. */
    float aspect(File file) { return entries.containsKey(file) ? entries.get(file).aspect : 16 / 9f; }

    private void load(File file, Entry entry, int expected) {
        Tasks.io().execute(() -> {
            if (generation != expected) return;
            try {
                BufferedImage image = read(file);
                Tasks.onMainThread(() -> {
                    if (generation != expected || entries.get(file) != entry) return;
                    entry.texture = Textures.of("pulse screenshot", image);
                    entry.aspect = image.getWidth() / (float) image.getHeight();
                    evict();
                });
            } catch (IOException | RuntimeException e) {
                LogManager.getLogger("Pulse/Screenshots").warn("Could not read {}: {}", file.getName(), e.toString());
            }
        });
    }

    /** Skips pixels while decoding, which needs far less memory than reading the full image. */
    private static BufferedImage read(File file) throws IOException {
        try (ImageInputStream input = ImageIO.createImageInputStream(file)) {
            Iterator<ImageReader> readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) throw new IOException("unknown image format");
            ImageReader reader = readers.next();
            try {
                reader.setInput(input, true, true);
                int step = Math.max(1, reader.getWidth(0) / TARGET_WIDTH);
                ImageReadParam param = reader.getDefaultReadParam();
                param.setSourceSubsampling(step, step, 0, 0);
                return reader.read(0, param);
            } finally {
                reader.dispose();
            }
        }
    }

    private void evict() {
        while (entries.size() > LIMIT) {
            File oldest = null;
            for (Map.Entry<File, Entry> candidate : entries.entrySet()) {
                if (oldest == null || candidate.getValue().lastUsed < entries.get(oldest).lastUsed) oldest = candidate.getKey();
            }
            remove(oldest);
        }
    }

    void remove(File file) {
        Entry entry = entries.remove(file);
        if (entry != null && entry.texture != null) entry.texture.close();
    }

    void close() {
        generation++;
        for (Entry entry : entries.values()) if (entry.texture != null) entry.texture.close();
        entries.clear();
    }
}
