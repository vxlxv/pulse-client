package dev.pulse.client.modules.visual;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.textures.FilterMode;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPassLayouts;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.util.Optional;

/** Draws one picture onto another. */
final class MotionBlurPass {
    private static final RenderPipeline PIPELINE = RenderPipeline.builder()
            .withLocation(Identifier.fromNamespaceAndPath("pulse", "pipeline/motion_blur"))
            .withVertexShader("core/screentriangle")
            .withFragmentShader(Identifier.fromNamespaceAndPath("pulse", "core/motion_blur"))
            .withBindGroupLayout(BindGroupLayouts.IN_SAMPLER)
            .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
            .withColorTargetState(new ColorTargetState(Optional.of(BlendFunction.TRANSLUCENT), ColorTargetState.WRITE_COLOR))
            .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
            .build();

    private MotionBlurPass() { }

    static RenderTarget target(int width, int height) { return new TextureTarget("Pulse motion blur", width, height, GpuFormat.RGBA8_UNORM, null); }

    static void copy(RenderTarget from, RenderTarget to) { draw(from, to, RenderPipelines.TRACY_BLIT, null); }

    static void blend(RenderTarget from, RenderTarget to, float alpha) {
        draw(from, to, PIPELINE, RenderSystem.getDynamicUniforms().writeTransform(new Matrix4f(), new Vector4f(1, 1, 1, alpha), new Vector3f(), new Matrix4f()));
    }

    private static void draw(RenderTarget from, RenderTarget to, RenderPipeline pipeline, GpuBufferSlice transform) {
        try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "Pulse motion blur", RenderPassLayouts.COLOR_ONLY, to.getColorTextureView())) {
            pass.setPipeline(RenderSystem.getCompiledPipeline(pipeline, pass.activeSubpass()));
            RenderSystem.bindDefaultUniforms(pass);
            if (transform != null) pass.setUniform("DynamicTransforms", transform);
            pass.setUniform("InSampler", from.getColorTextureView(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST));
            pass.draw(3, 1, 0, 0);
        }
    }
}
