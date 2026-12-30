package dev.pulse.client.render;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.gui.render.state.GuiElementRenderState;
import net.minecraft.client.renderer.RenderPipelines;
import org.joml.Matrix3x2f;

import java.util.Arrays;

/** Coloured, optionally textured quads that go through the game's own GUI pipelines. */
final class Mesh implements GuiElementRenderState {
    private static final int STRIDE = 4;

    private final Matrix3x2f pose = new Matrix3x2f(Gfx.graphics().pose());
    private final ScreenRectangle scissor = Gfx.scissor();
    private final TextureSetup texture;
    private float[] data = new float[STRIDE * 64];
    private int[] colors = new int[64];
    private int vertices;
    private float minX = Float.MAX_VALUE;
    private float minY = Float.MAX_VALUE;
    private float maxX = -Float.MAX_VALUE;
    private float maxY = -Float.MAX_VALUE;
    private ScreenRectangle bounds;

    /** @param texture null for plain colours */
    Mesh(TextureSetup texture) { this.texture = texture; }

    private void vertex(float x, float y, float u, float v, int argb) {
        if (vertices == colors.length) {
            colors = Arrays.copyOf(colors, vertices * 2);
            data = Arrays.copyOf(data, vertices * 2 * STRIDE);
        }
        int at = vertices * STRIDE;
        data[at] = x;
        data[at + 1] = y;
        data[at + 2] = u;
        data[at + 3] = v;
        colors[vertices++] = argb;
        minX = Math.min(minX, x);
        minY = Math.min(minY, y);
        maxX = Math.max(maxX, x);
        maxY = Math.max(maxY, y);
    }

    /** Four corners in order around the quad. The game culls clockwise quads, so those are reversed. */
    void quad(float x1, float y1, int c1, float x2, float y2, int c2, float x3, float y3, int c3, float x4, float y4, int c4) {
        float area = (x3 - x1) * (y4 - y2) - (x4 - x2) * (y3 - y1);
        vertex(x1, y1, 0, 0, c1);
        if (area <= 0) {
            vertex(x2, y2, 0, 0, c2);
            vertex(x3, y3, 0, 0, c3);
            vertex(x4, y4, 0, 0, c4);
        } else {
            vertex(x4, y4, 0, 0, c4);
            vertex(x3, y3, 0, 0, c3);
            vertex(x2, y2, 0, 0, c2);
        }
    }

    void image(float x1, float y1, float x2, float y2, float u1, float v1, float u2, float v2, int argb) {
        vertex(x1, y1, u1, v1, argb);
        vertex(x1, y2, u1, v2, argb);
        vertex(x2, y2, u2, v2, argb);
        vertex(x2, y1, u2, v1, argb);
    }

    void submit() {
        if (vertices == 0) return;
        int x = (int) Math.floor(minX);
        int y = (int) Math.floor(minY);
        ScreenRectangle area = new ScreenRectangle(x, y, (int) Math.ceil(maxX) - x, (int) Math.ceil(maxY) - y).transformMaxBounds(pose);
        bounds = scissor == null ? area : scissor.intersection(area);
        if (bounds != null) Gfx.submit(this);
    }

    @Override public void buildVertices(VertexConsumer consumer) {
        for (int i = 0; i < vertices; i++) {
            int at = i * STRIDE;
            VertexConsumer vertex = consumer.addVertexWith2DPose(pose, data[at], data[at + 1]);
            if (texture != null) vertex.setUv(data[at + 2], data[at + 3]);
            vertex.setColor(colors[i]);
        }
    }

    @Override public RenderPipeline pipeline() { return texture == null ? RenderPipelines.GUI : RenderPipelines.GUI_TEXTURED; }
    @Override public TextureSetup textureSetup() { return texture == null ? TextureSetup.noTexture() : texture; }
    @Override public ScreenRectangle scissorArea() { return scissor; }
    @Override public ScreenRectangle bounds() { return bounds; }
}
