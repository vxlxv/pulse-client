package dev.pulse.client.modules.cosmetics;

import dev.pulse.client.render.Gfx;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.Textures;
import dev.pulse.client.ui.Ui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.texture.DynamicTexture;
import org.joml.Matrix3x2f;
import org.joml.Quaternionf;
import org.joml.Vector2f;
import org.joml.Vector3f;

import java.awt.image.BufferedImage;

/** An uploaded picture for the menu, and the figure of the own player. */
final class Picture {
    private final DynamicTexture texture;

    Picture(BufferedImage image) { texture = Textures.of("pulse cosmetic", image); }

    void draw(float x, float y, float w, float h) { Render2D.image(texture, x, y, w, h, 1); }

    void close() { texture.close(); }

    static boolean hasPlayer() { return Minecraft.getInstance().player != null; }

    /** The figure from the front, turned towards the mouse, or from behind. */
    static void player(Ui ui, float x, float y, float w, float h, boolean back) {
        LocalPlayer player = Minecraft.getInstance().player;
        EntityRenderState state = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(player).createRenderState(player, 1);
        state.lightCoords = 0xF000F0;
        state.shadowPieces.clear();
        state.outlineColor = 0;
        float yaw = back ? 0 : (float) Math.atan((x + w / 2 - ui.mouseX()) / 40);
        float pitch = back ? 0 : (float) Math.atan((y + h * 0.2f - ui.mouseY()) / 40);
        if (state instanceof LivingEntityRenderState living) {
            living.bodyRot = back ? 25 : 180 + yaw * 20;
            living.yRot = yaw * 20;
            living.xRot = -pitch * 20;
            living.scale = 1;
        }
        // The game draws the figure into a picture of its own, which needs its place on the screen instead of the current matrix.
        Matrix3x2f pose = Gfx.graphics().pose();
        Vector2f from = pose.transformPosition(new Vector2f(x, y));
        Vector2f to = pose.transformPosition(new Vector2f(x + w, y + h));
        Quaternionf tilt = new Quaternionf().rotateX((float) Math.toRadians(pitch * 20));
        Quaternionf rotation = new Quaternionf().rotateZ((float) Math.PI).mul(tilt);
        Gfx.graphics().submitEntityRenderState(state, (to.y - from.y) / 2.15f, new Vector3f(0, player.getBbHeight() / 2 + 0.06f, 0), rotation, tilt,
                Math.round(from.x), Math.round(from.y), Math.round(to.x), Math.round(to.y));
    }
}
