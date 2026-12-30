package dev.pulse.client.render;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.texture.DynamicTexture;

import java.awt.image.BufferedImage;

public final class Textures {
    private Textures() { }

    /** Uploads a picture. The caller closes the texture. Main thread only. */
    public static DynamicTexture of(String name, BufferedImage image) {
        NativeImage pixels = new NativeImage(image.getWidth(), image.getHeight(), false);
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) pixels.setPixel(x, y, image.getRGB(x, y));
        }
        return new DynamicTexture(() -> name, pixels);
    }
}
