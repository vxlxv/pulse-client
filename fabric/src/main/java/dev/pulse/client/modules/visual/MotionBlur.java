package dev.pulse.client.modules.visual;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.util.OptionalInt;

/** Mixes each picture of the world with the previous one. The HUD and menus stay sharp. */
public final class MotionBlur extends Module {
    private static final RenderPipeline PIPELINE = RenderPipeline.builder()
            .withLocation(Identifier.fromNamespaceAndPath("pulse", "pipeline/motion_blur"))
            .withVertexShader("core/screenquad")
            .withFragmentShader(Identifier.fromNamespaceAndPath("pulse", "core/motion_blur"))
            .withSampler("InSampler")
            .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
            .withBlend(BlendFunction.TRANSLUCENT)
            .withDepthWrite(false)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withColorWrite(true, false)
            .withVertexFormat(DefaultVertexFormat.EMPTY, VertexFormat.Mode.TRIANGLES)
            .build();
    private static MotionBlur instance;

    private final NumberSetting strength = add(new NumberSetting("strength", "Strength", "The same at every frame rate", 40, 5, 90, 5, "%"));
    /** The previous picture, or null. */
    private RenderTarget previous;
    private long lastFrame;

    public MotionBlur() {
        super("motion_blur", "Motion Blur", "Lets movements leave a soft trail", Category.VISUAL, "wind");
        instance = this;
    }

    @Override protected void onDisable() {
        if (previous != null) previous.destroyBuffers();
        previous = null;
    }

    /** Share of the old picture that is left after the given time. The setting refers to 60 frames per second. */
    static float remaining(double strength, double seconds) { return (float) Math.pow(strength, seconds * 60); }

    /** Called when the world is finished and nothing of the interface has been drawn. */
    public static void afterWorld() { if (instance != null && instance.isEnabled()) instance.blend(); }

    private void blend() {
        RenderTarget main = Minecraft.getInstance().getMainRenderTarget();
        long now = System.nanoTime();
        double seconds = (now - lastFrame) / 1.0e9;
        lastFrame = now;
        boolean usable = previous != null && previous.width == main.width && previous.height == main.height;
        if (!usable) {
            if (previous != null) previous.destroyBuffers();
            previous = new TextureTarget("Pulse motion blur", main.width, main.height, false);
        } else if (seconds < 0.25) {
            draw(previous, main, PIPELINE, remaining(strength.get() / 100, seconds));
        }
        draw(main, previous, RenderPipelines.TRACY_BLIT, 1);
    }

    /** A pass instead of a plain copy, because copying textures does nothing on some drivers. */
    private static void draw(RenderTarget from, RenderTarget to, RenderPipeline pipeline, float alpha) {
        GpuBufferSlice transform = RenderSystem.getDynamicUniforms().writeTransform(new Matrix4f(), new Vector4f(1, 1, 1, alpha), new Vector3f(), new Matrix4f());
        try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "Pulse motion blur", to.getColorTextureView(), OptionalInt.empty())) {
            pass.setPipeline(pipeline);
            RenderSystem.bindDefaultUniforms(pass);
            pass.setUniform("DynamicTransforms", transform);
            pass.bindTexture("InSampler", from.getColorTextureView(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST));
            pass.draw(0, 3);
        }
    }
}
