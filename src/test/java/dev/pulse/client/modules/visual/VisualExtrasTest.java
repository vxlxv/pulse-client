package dev.pulse.client.modules.visual;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VisualExtrasTest {
    @Test void nightMayPassMidnight() {
        assertTrue(NightLight.within(23, 20, 7));
        assertTrue(NightLight.within(0, 20, 7));
        assertTrue(NightLight.within(20, 20, 7));
        assertFalse(NightLight.within(7, 20, 7));
        assertFalse(NightLight.within(12, 20, 7));
        assertTrue(NightLight.within(12, 9, 17));
        assertFalse(NightLight.within(17, 9, 17));
        assertTrue(NightLight.within(3, 5, 5));
    }

    @Test void barsKeepTheFormat() {
        assertArrayEquals(new float[] {0, 45}, CinemaBars.bars(720, 450, "2 : 1"), 0.01f);
        assertArrayEquals(new float[] {60, 0}, CinemaBars.bars(720, 450, "4 : 3"), 0.01f);
        assertArrayEquals(new float[] {0, 0}, CinemaBars.bars(400, 300, "4 : 3"), 0.01f);
    }

    @Test void gridHasItsLines() {
        assertEquals(2, PhotoGrid.lines("Thirds").length);
        assertEquals(1, PhotoGrid.lines("Golden ratio")[0] + PhotoGrid.lines("Golden ratio")[1], 1e-6);
        assertEquals(0, PhotoGrid.lines("Diagonals").length);
    }
}
