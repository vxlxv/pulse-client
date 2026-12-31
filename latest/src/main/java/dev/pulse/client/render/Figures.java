package dev.pulse.client.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Draws entities into the interface. */
public final class Figures {
    private static final float DEGREES = 20;

    private Figures() { }

    /** The game's own method always looks at the mouse; this one at a given place. */
    public static void lookingAt(GuiGraphicsExtractor graphics, int x0, int y0, int x1, int y1, float size, float offset, float lookX, float lookY, LivingEntity entity) {
        EntityRenderState state = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(entity).createRenderState(entity, 1);
        state.shadowPieces.clear();
        state.outlineColor = 0;
        state.nameTag = null;
        float yaw = (float) Math.atan(((x0 + x1) / 2f - lookX) / 40);
        float pitch = (float) Math.atan(((y0 + y1) / 2f - lookY) / 40);
        if (state instanceof LivingEntityRenderState living) {
            living.boundingBoxHeight /= living.scale;
            living.boundingBoxWidth /= living.scale;
            living.scale = 1;
            living.bodyRot = 180 + yaw * DEGREES;
            living.yRot = yaw * DEGREES;
            living.xRot = -pitch * DEGREES;
        }
        Quaternionf tilt = new Quaternionf().rotateX((float) Math.toRadians(pitch * DEGREES));
        Quaternionf rotation = new Quaternionf().rotateZ((float) Math.PI).mul(tilt);
        graphics.entity(state, size, new Vector3f(0, state.boundingBoxHeight / 2 + offset, 0), rotation, tilt, x0, y0, x1, y1);
    }
}
