package dev.pulse.client.modules.visual;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class VisualLogicTest {
    @Test void zoomEasesTheSameAtAnyFrameRate() {
        ZoomState slow = new ZoomState();
        ZoomState fast = new ZoomState();
        slow.start(4);
        fast.start(4);
        for (int i = 0; i < 3; i++) slow.update(1 / 30.0, 16);
        for (int i = 0; i < 24; i++) fast.update(1 / 240.0, 16);
        assertEquals(slow.value(), fast.value(), 1e-6);
        assertTrue(slow.value() > 2 && slow.value() < 4);
        slow.stop();
        for (int i = 0; i < 60; i++) slow.update(1 / 30.0, 16);
        assertEquals(1, slow.value());
    }

    @Test void wheelStaysInRange() {
        ZoomState state = new ZoomState();
        state.start(4);
        for (int i = 0; i < 50; i++) state.scroll(1);
        state.update(1, 0);
        assertEquals(ZoomState.MAX, state.value());
        for (int i = 0; i < 50; i++) state.scroll(-1);
        state.update(1, 0);
        assertEquals(1.1, state.value(), 1e-9);
    }

    @Test void lightFallsOffAndKeepsSkyLight() {
        LightField field = new LightField(new LightField.Source[] {new LightField.Source(0.5, 0.5, 0.5, 14)}, 8);
        assertEquals(14, field.levelAt(0, 0, 0), 1e-9);
        assertEquals(7, field.levelAt(4, 0, 0), 1e-9);
        assertEquals(0, field.levelAt(8, 0, 0), 1e-9);
        assertEquals(15 << 20 | 112, field.raise(15 << 20 | 2 << 4, 4, 0, 0));
        assertEquals(12 << 4, field.raise(12 << 4, 4, 0, 0));
    }

    @Test void densityLetsTheRightShareThrough() {
        for (int percent : new int[] {0, 5, 50, 100}) {
            DensityGate gate = new DensityGate();
            int passed = 0;
            for (int i = 0; i < 1000; i++) if (gate.pass(percent)) passed++;
            assertEquals(percent * 10, passed);
        }
    }

    @Test void brightens() {
        // The same fade whether the game draws it in one step or in many.
        float steps = 0;
        for (int i = 0; i < 10; i++) steps = Fullbright.fade(steps, 1, 0.02);
        assertEquals(Fullbright.fade(0, 1, 0.2), steps, 1e-4);
        assertEquals(1, Fullbright.fade(0, 1, 2), 0);
        assertEquals(0, Fullbright.fade(1, 0, 2), 0);
    }

    @Test void damageTintGrowsWithLostHealth() {
        assertEquals(0, DamageTint.strength(0, 10, 3));
        assertEquals(0.5f, DamageTint.strength(0, 1.5f, 3), 1e-4);
        assertEquals(1, DamageTint.strength(1, 10, 3));
        assertEquals(0, DamageTint.strength(0, 1, 0));
    }

    @Test void motionBlurIsTheSameAtEveryFrameRate() {
        float oneSlowFrame = MotionBlur.remaining(0.5, 1 / 30.0);
        float twoFastFrames = MotionBlur.remaining(0.5, 1 / 60.0) * MotionBlur.remaining(0.5, 1 / 60.0);
        assertEquals(oneSlowFrame, twoFastFrames, 1e-5);
    }

    @Test void enchantmentGlintTintsTheBrightnessOfEachPixel() {
        assertEquals(0xFF06282D, EnchantmentGlint.tint(0xFF102030, 0x22D3EE));
        assertEquals(0xFF000000, EnchantmentGlint.tint(0xFF000000, 0xFFFFFFFF));
    }
}
