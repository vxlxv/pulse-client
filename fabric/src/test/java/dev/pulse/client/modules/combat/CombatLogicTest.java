package dev.pulse.client.modules.combat;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CombatLogicTest {
    @Test void comboEndsWhenHitOrAfterPause() {
        ComboState combo = new ComboState();
        combo.hit(1000);
        combo.hit(1500);
        assertEquals(2, combo.count(2000, 3000));
        combo.end();
        assertEquals(0, combo.count(2000, 3000));
        combo.hit(3000);
        assertEquals(0, combo.count(6001, 3000));
        assertEquals(2, combo.best());
    }

    @Test void bowPowerFollowsVanillaCurve() {
        assertEquals(0, BowCharge.power(0));
        assertEquals(1.25f / 3, BowCharge.power(10), 1e-4);
        assertEquals(1, BowCharge.power(20));
        assertEquals(1, BowCharge.power(400));
    }

    @Test void hitOverlayPixelKeepsTheOriginalColour() {
        assertEquals(0x7F8B5CFF, HitColor.pixel(0x808B5CFF));
        assertEquals(0xFF000000, HitColor.pixel(0x00000000));
    }
}
