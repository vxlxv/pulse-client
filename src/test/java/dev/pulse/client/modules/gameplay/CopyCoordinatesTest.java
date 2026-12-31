package dev.pulse.client.modules.gameplay;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CopyCoordinatesTest {
    @Test void formats() {
        assertEquals("100 64 -200", CopyCoordinates.text("100 64 -200", 100, 64, -200));
        assertEquals("X: 100, Y: 64, Z: -200", CopyCoordinates.text("X: 100, Y: 64, Z: -200", 100, 64, -200));
        assertEquals("/tp 100 64 -200", CopyCoordinates.text("/tp 100 64 -200", 100, 64, -200));
    }
}
