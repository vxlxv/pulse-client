package dev.pulse.client.render;

import dev.pulse.client.mixin.visual.OverlayTextureAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;

/** The colour that entities take on when they are hurt. */
public final class HurtOverlay {
    private HurtOverlay() { }

    /** The upper half of the overlay texture belongs to entities that were hurt. */
    public static void paint(int argb) {
        DynamicTexture texture = ((OverlayTextureAccessor) Minecraft.getInstance().gameRenderer.overlayTexture()).pulse$texture();
        for (int y = 0; y < 8; y++) for (int x = 0; x < 16; x++) texture.getPixels().setPixel(x, y, argb);
        texture.upload();
    }
}
