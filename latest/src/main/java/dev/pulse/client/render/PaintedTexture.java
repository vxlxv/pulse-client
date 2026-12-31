package dev.pulse.client.render;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.texture.TextureProvider;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;

import java.nio.file.Path;

/** Pixels the game turns into a texture whenever it needs one, also again after a change of resource packs. */
public record PaintedTexture(int width, int height, int[] argb) implements TextureProvider<PaintedTexture, TextureResources>, TextureProvider.IntermediaryResources {
    @Override public PaintedTexture prepareState(ResourceManager resources, Identifier id) { return this; }
    @Override public PaintedTexture missingState() { return this; }

    @Override public TextureResources createTexture(PaintedTexture state, Identifier id) {
        try (NativeImage image = new NativeImage(width, height, false)) {
            for (int y = 0; y < height; y++) for (int x = 0; x < width; x++) image.setPixel(x, y, argb[y * width + x]);
            return TextureResources.from2dImage(id::toString, image);
        }
    }

    @Override public void releaseTexture(TextureResources texture) { texture.close(); }
    @Override public void dumpContents(Identifier id, Path folder, TextureResources texture) { texture.dumpContents(id, folder); }
    @Override public void close() { }
}
