package dev.pulse.client.render;

import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.minecraft.util.ARGB;

/** The colour that entities take on when they are hurt. The game's own texture cannot be changed any more, so this one takes its place. */
public final class HurtOverlay {
    private static final int SIZE = 16;
    private static DynamicTexture texture;

    private HurtOverlay() { }

    /** The upper half of the texture belongs to entities that were hurt. The lower one is the same as the game's: white, fading out to the right. */
    public static void paint(int argb) {
        if (texture == null) texture = new DynamicTexture("pulse hurt overlay", SIZE, SIZE, false);
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) texture.getPixels().setPixel(x, y, y < SIZE / 2 ? argb : ARGB.white((int) ((1 - x / 15f * 0.75f) * 255)));
        }
        texture.upload();
    }

    public static GpuTextureView replace(GpuTextureView original) { return texture == null ? original : texture.getTextureView(); }
}
