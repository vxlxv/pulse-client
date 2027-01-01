package dev.pulse.client.modules.scene;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GuidesTest {
    @Test void circlesAreClosedAndSymmetric() {
        for (int radius = 1; radius <= 64; radius++) {
            List<int[]> cells = RingCells.of(radius);
            Set<String> places = new HashSet<>();
            for (int[] cell : cells) places.add(cell[0] + " " + cell[1]);
            for (int[] cell : cells) {
                assertTrue(places.contains(-cell[0] + " " + cell[1]) && places.contains(cell[1] + " " + cell[0]));
                int neighbours = 0;
                for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) if (places.contains(cell[0] + x + " " + (cell[1] + z))) neighbours++;
                assertTrue(neighbours >= 3, "gap at radius " + radius);
            }
            assertTrue(places.contains(radius + " 0"));
        }
    }

    @Test void sharedEdgesAreDrawnOnce() {
        assertEquals(4, RingCells.outlines(Arrays.asList(new int[][] {{0, 0}}), 0, 0, 0).size());
        assertEquals(7, RingCells.outlines(Arrays.asList(new int[][] {{0, 0}, {1, 0}}), 0, 0, 0).size());
        assertArrayEquals(new double[] {10, 5, 20, 11, 5, 20}, RingCells.outlines(Arrays.asList(new int[][] {{0, 0}}), 10, 5, 20).get(0));
    }

    @Test void gridStaysInPlace() {
        assertArrayEquals(new int[] {-5, 0, 5, 10}, BuildGrid.marks(2, 5, 8));
        assertArrayEquals(new int[] {-5, 0, 5, 10}, BuildGrid.marks(2.9, 5, 8));
        assertArrayEquals(new int[] {-20, -15}, BuildGrid.marks(-17, 5, 4));
    }

    @Test void mirrorKeepsTheDistance() {
        int[] center = {10, 64, -10};
        int[] block = {13, 70, -8};
        assertArrayEquals(new int[] {7, 70, -8}, MirrorGuide.mirrored(block, center, "East and west").get(0));
        assertArrayEquals(new int[] {13, 70, -12}, MirrorGuide.mirrored(block, center, "North and south").get(0));
        assertEquals(3, MirrorGuide.mirrored(block, center, "Both").size());
        assertArrayEquals(new int[] {7, 70, -12}, MirrorGuide.mirrored(block, center, "Both").get(2));
    }

    @Test void trailRingAndLevels() {
        assertEquals(0, MotionTrail.strength(0, 1), 1e-9);
        assertEquals(1, MotionTrail.strength(9, 10), 1e-9);
        assertEquals(4, LandingRing.size(200), 1e-6);
        assertTrue(LevelEffect.reached(4, 5, 5));
        assertTrue(LevelEffect.reached(4, 11, 5));
        assertFalse(LevelEffect.reached(5, 6, 5));
        assertFalse(LevelEffect.reached(30, 0, 1));
    }
}
