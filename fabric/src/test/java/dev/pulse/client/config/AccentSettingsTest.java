package dev.pulse.client.config;

import dev.pulse.client.render.Theme;
import dev.pulse.client.setting.ColorSetting;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class AccentSettingsTest {
    private final AccentSettings accent = new ClientSettings().accent;

    @AfterEach void restore() { Theme.accent(() -> Theme.PURPLE, () -> Theme.CYAN); }

    @Test void theDefaultLooksAsBefore() {
        assertEquals(Theme.PURPLE, Theme.primary());
        assertEquals(Theme.CYAN, Theme.secondary());
        assertEquals(0xFF7A48F5, Theme.button(Theme.primaryShade(0xFF7A48F5)));
        assertEquals(0xFF16B5CF, Theme.button(Theme.secondaryShade(0xFF16B5CF)));
    }

    @Test void untouchedColoursFollowAndChosenOnesStay() {
        ColorSetting untouched = new ColorSetting("a", "A", "", 0x808B5CFF);
        ColorSetting chosen = new ColorSetting("b", "B", "", 0x808B5CFF);
        ColorSetting other = new ColorSetting("c", "C", "", 0xFFFFFFFF);
        chosen.set(0xFF8B5CFF);
        accent.palette.set("Emerald");
        assertEquals(0x8010B981, untouched.argb());
        assertEquals(0xFF8B5CFF, chosen.argb());
        assertEquals(0xFFFFFFFF, other.argb());
        assertEquals("\"#808B5CFF\"", untouched.toJson().toString());
    }

    @Test void customColoursApplyAndButtonsStayReadable() {
        accent.palette.set(AccentSettings.CUSTOM);
        accent.first.set(0x00FFFFFF);
        assertEquals(0xFFFFFFFF, Theme.primary());
        assertNotEquals(0xFFFFFFFF, Theme.button(Theme.primaryShade(0xFF7A48F5)));
        accent.first.set(0xFF000000);
        assertEquals(0xFF000000, Theme.primaryShade(0xFF7A48F5));
    }
}
