package dev.pulse.client.modules.scene;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** The blocks of a circle on the ground, as offsets from its centre. */
final class RingCells {
    private RingCells() { }

    static List<int[]> of(int radius) {
        List<int[]> cells = new ArrayList<>();
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                if (Math.abs(Math.sqrt(x * x + z * z) - radius) < 0.5) cells.add(new int[] {x, z});
            }
        }
        return cells;
    }

    /** The outlines of these cells at a place in the world; a line between two cells is drawn once. */
    static List<double[]> outlines(List<int[]> cells, double x, double y, double z) {
        Set<String> seen = new HashSet<>();
        List<double[]> lines = new ArrayList<>();
        for (int[] cell : cells) {
            for (int side = 0; side < 4; side++) {
                int ax = cell[0] + (side == 1 ? 1 : 0);
                int az = cell[1] + (side == 2 ? 1 : 0);
                int bx = ax + (side == 0 || side == 2 ? 1 : 0);
                int bz = az + (side == 1 || side == 3 ? 1 : 0);
                if (seen.add(ax + " " + az + " " + bx + " " + bz)) lines.add(new double[] {x + ax, y, z + az, x + bx, y, z + bz});
            }
        }
        return lines;
    }
}
