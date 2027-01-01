package dev.pulse.client.modules.visual;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OverlaysTest {
    @Test void linesGrowWithTheSpeed() {
        assertEquals(0, SpeedLines.strength(5, 7), 1e-6);
        assertEquals(0.5, SpeedLines.strength(10.5, 7), 1e-6);
        assertEquals(1, SpeedLines.strength(60, 7), 1e-6);
    }

    @Test void keysFitIntoASlot() {
        assertEquals("1", HotbarStyle.label("1"));
        assertEquals("M4", HotbarStyle.label("Button 4"));
        assertEquals("SPA", HotbarStyle.label("SPACE"));
        assertEquals("", HotbarStyle.label(" "));
    }
}
