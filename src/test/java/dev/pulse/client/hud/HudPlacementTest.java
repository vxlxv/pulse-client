package dev.pulse.client.hud;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class HudPlacementTest {
    @Test void fillsTheScreenWithoutOverlaps() {
        List<float[]> taken = new ArrayList<>();
        for (int i = 0; i < 40; i++) {
            float[] place = HudPlacement.find(80, 20, 640, 360, taken);
            for (float[] other : taken) {
                assertFalse(place[0] < other[0] + 80 && other[0] < place[0] + 80 && place[1] < other[1] + 20 && other[1] < place[1] + 20);
            }
            taken.add(new float[] {place[0], place[1], 80, 20});
        }
    }

    @Test void fallsBackToTheCornerWhenNothingIsFree() {
        List<float[]> taken = new ArrayList<>();
        taken.add(new float[] {0, 0, 640, 360});
        assertArrayEquals(new float[] {4, 4}, HudPlacement.find(80, 20, 640, 360, taken));
    }
}
