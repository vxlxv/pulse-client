package dev.pulse.client.render;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import java.util.function.Supplier;
import net.minecraft.client.renderer.texture.TextureProvider;
import net.minecraft.client.renderer.texture.TextureResources;

/** A texture whose pixels can be changed. Minecraft had such a class until 26.3. Main thread only. */
public final class DynamicTexture implements AutoCloseable {
    private final NativeImage pixels;
    private final TextureResources resources;
    private boolean closed;

    public DynamicTexture(Supplier<String> name, NativeImage pixels) {
        this.pixels = pixels;
        this.resources = TextureResources.from2dImage(name, pixels);
    }

    public DynamicTexture(String name, int width, int height, boolean clear) { this(() -> name, new NativeImage(width, height, clear)); }

    public NativeImage getPixels() { return pixels; }
    public GpuTextureView getTextureView() { return resources.textureView(); }
    public TextureResources resources() { return resources; }

    /** For registering under a name. Takes the pixels over; the texture itself is closed. */
    public TextureProvider<PaintedTexture, TextureResources> provider() {
        PaintedTexture painted = new PaintedTexture(pixels.getWidth(), pixels.getHeight(), pixels.getPixels());
        close();
        return painted;
    }

    public void upload() { pixels.writeToGpuTexture(RenderSystem.getDevice().createCommandEncoder(), resources.texture()); }

    @Override public void close() {
        if (closed) return;
        closed = true;
        pixels.close();
        resources.close();
    }
}
