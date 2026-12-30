package dev.pulse.client.modules.scene;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SceneLogicTest {
    @Test void convertsTheTimeOfDay() {
        assertEquals(0, TimeChanger.ticks(6));
        assertEquals(6000, TimeChanger.ticks(12));
        assertEquals(18000, TimeChanger.ticks(0));
        assertEquals(17750, TimeChanger.ticks(23.75));
    }

    @Test void weakensFovChanges() {
        assertEquals(1, FovEffects.weaken(1.3f, 0), 1e-6);
        assertEquals(1.3f, FovEffects.weaken(1.3f, 100), 1e-6);
        assertEquals(0.85f, FovEffects.bowFactor(40), 1e-6);
        assertEquals(1, FovEffects.bowFactor(0), 1e-6);
    }

    @Test void tintKeepsNightsDark() {
        assertEquals(0, SkyColor.tint(0, 0, 255, 1), 1e-9);
        assertEquals(0.5, SkyColor.tint(0.5, 1, 255, 0), 1e-9);
        assertEquals(1, SkyColor.tint(0.5, 1, 255, 1), 1e-9);
    }

    @Test void fogAndSkyReturnOriginalWhenThereIsNoEnabledTint() {
        assertEquals(0xFF102030, SkyColor.sky(0xFF102030));
        assertEquals(0xFF102030, SkyColor.fog(0xFF102030));
    }

    @Test void formatsTheFuse() {
        assertEquals("4.0", TntTimer.text(80));
        assertEquals("0.0", TntTimer.text(-1));
    }
}
