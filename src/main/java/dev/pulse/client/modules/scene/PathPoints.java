package dev.pulse.client.modules.scene;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/** The way that was walked, at most a set number of points long. A jump of more than a few blocks starts it again. */
final class PathPoints {
    private static final double STEP = 0.6;
    private static final double JUMP = 10;

    private final Deque<double[]> points = new ArrayDeque<>();

    void add(double x, double y, double z, int limit) {
        double[] last = points.peekLast();
        if (last != null) {
            double away = Math.sqrt((x - last[0]) * (x - last[0]) + (y - last[1]) * (y - last[1]) + (z - last[2]) * (z - last[2]));
            if (away < STEP) return;
            if (away > JUMP) points.clear();
        }
        points.addLast(new double[] {x, y, z});
        while (points.size() > limit) points.removeFirst();
    }

    void clear() { points.clear(); }

    int size() { return points.size(); }

    List<double[]> segments() {
        List<double[]> segments = new ArrayList<>();
        double[] last = null;
        for (double[] point : points) {
            if (last != null) segments.add(new double[] {last[0], last[1], last[2], point[0], point[1], point[2]});
            last = point;
        }
        return segments;
    }
}
