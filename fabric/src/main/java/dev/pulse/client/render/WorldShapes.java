package dev.pulse.client.render;

import net.minecraft.client.Minecraft;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.gizmos.TextGizmo;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.List;

/**
 * Coloured shapes at world coordinates, hidden behind blocks like everything else. Uses the game's own gizmos, so it
 * works with every renderer. Call while a WorldRenderEvent is delivered.
 */
public final class WorldShapes {
    /** Matrices of the world picture that is being drawn. Points are relative to the camera. */
    public static final Matrix4f VIEW = new Matrix4f();
    public static final Matrix4f PROJECTION = new Matrix4f();

    private WorldShapes() { }

    public static Vec3 camera() { return Minecraft.getInstance().gameRenderer.getMainCamera().position(); }

    /** Where the entity is drawn in this frame. */
    public static Vec3 position(Entity entity, float partialTicks) { return entity.getPosition(partialTicks); }

    public static void line(Vec3 from, Vec3 to, int argb, float width) { Gizmos.line(from, to, argb, width); }

    public static void outline(AABB box, int argb, float width) { Gizmos.cuboid(box, GizmoStyle.stroke(argb, width)); }

    public static void fill(AABB box, int argb) { Gizmos.cuboid(box, GizmoStyle.fill(argb)); }

    public static void quad(Vec3 a, Vec3 b, Vec3 c, Vec3 d, int argb) { Gizmos.rect(a, b, c, d, GizmoStyle.fill(argb)); }

    /** Lines from x, y, z to x, y, z. */
    public static void lines(List<double[]> segments, int argb, float width) {
        for (double[] s : segments) line(new Vec3(s[0], s[1], s[2]), new Vec3(s[3], s[4], s[5]), argb, width);
    }

    public static void text(String text, double x, double y, double z, int argb, float scale) { text(text, new Vec3(x, y, z), argb, scale); }

    /** Text that faces the viewer. */
    public static void text(String text, Vec3 position, int argb, float scale) {
        Gizmos.billboardText(text, position, TextGizmo.Style.forColorAndCentered(argb).withScale(scale));
    }
}
