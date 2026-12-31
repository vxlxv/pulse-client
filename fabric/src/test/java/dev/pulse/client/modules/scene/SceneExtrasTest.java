package dev.pulse.client.modules.scene;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SceneExtrasTest {
    @Test void pathSkipsSmallStepsAndRestartsAfterTeleports() {
        PathPoints path = new PathPoints();
        path.add(0, 64, 0, 100);
        path.add(0.3, 64, 0, 100);
        assertEquals(1, path.size());
        path.add(1, 64, 0, 100);
        path.add(2, 64, 0, 100);
        assertEquals(2, path.segments().size());
        assertArrayEquals(new double[] {0, 64, 0, 1, 64, 0}, path.segments().get(0));
        path.add(500, 64, 0, 100);
        assertEquals(1, path.size());
        assertTrue(path.segments().isEmpty());
        for (int i = 0; i < 300; i++) path.add(500 + i, 64, 0, 50);
        assertEquals(50, path.size());
    }

    @Test void rulerCountsBothEnds() {
        assertEquals("1 x 1 x 1", Ruler.size(new int[] {5, 5, 5}, new int[] {5, 5, 5}));
        assertEquals("4 x 3 x 1", Ruler.size(new int[] {-1, 10, 0}, new int[] {2, 8, 0}));
        assertEquals(5, Ruler.distance(new int[] {0, 0, 0}, new int[] {3, 0, 4}), 1e-9);
    }

    @Test void auraStaysAroundThePlayer() {
        for (String shape : new String[] {"Ring", "Spiral", "Crown"}) {
            for (double turn = -4; turn < 8; turn += 0.13) {
                double[] point = ParticleAura.point(shape, turn);
                assertTrue(Math.hypot(point[0], point[2]) < 0.81 && point[1] >= 0.1 && point[1] <= 2.1, shape + " " + turn);
            }
        }
    }

    @Test void labelNamesTheAmount() {
        assertEquals("Diamond", ItemLabels.text("Diamond", 1));
        assertEquals("Diamond x3", ItemLabels.text("Diamond", 3));
    }
}
