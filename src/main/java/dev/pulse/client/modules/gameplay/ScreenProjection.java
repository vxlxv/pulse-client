package dev.pulse.client.modules.gameplay;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

import java.nio.FloatBuffer;


/** Remembers the world camera, to place flat labels over points in the world. */
final class ScreenProjection {
    private final FloatBuffer buffer = BufferUtils.createFloatBuffer(16);
    private final float[] modelView = new float[16];
    private final float[] projection = new float[16];

    /** Call while the world is being drawn. */
    void capture() {
        read(GL11.GL_MODELVIEW_MATRIX, modelView);
        read(GL11.GL_PROJECTION_MATRIX, projection);
    }

    private void read(int matrix, float[] into) {
        buffer.clear();
        GL11.glGetFloat(matrix, buffer);
        buffer.get(into);
    }

    /** Position on a screen of the given size for a point relative to the camera, or null when it is behind the viewer. */
    float[] project(double x, double y, double z, float screenW, float screenH) { return project(modelView, projection, x, y, z, screenW, screenH); }

    static float[] project(float[] modelView, float[] projection, double x, double y, double z, float screenW, float screenH) {
        double[] eye = multiply(modelView, x, y, z, 1);
        double[] clip = multiply(projection, eye[0], eye[1], eye[2], eye[3]);
        if (clip[3] <= 0.01) return null;
        return new float[] {(float) ((clip[0] / clip[3] + 1) / 2 * screenW), (float) ((1 - clip[1] / clip[3]) / 2 * screenH)};
    }

    /** Column-major, as OpenGL stores it. */
    private static double[] multiply(float[] m, double x, double y, double z, double w) {
        double[] result = new double[4];
        for (int row = 0; row < 4; row++) result[row] = m[row] * x + m[row + 4] * y + m[row + 8] * z + m[row + 12] * w;
        return result;
    }
}
