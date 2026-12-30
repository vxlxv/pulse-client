package dev.pulse.client.modules.screen;

import dev.pulse.client.event.HudElementEvent;
import dev.pulse.client.event.SubscribeEvent;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.BooleanSetting;

import java.util.EnumMap;
import java.util.Map;

public final class VanillaHud extends Module {
    private final Map<HudElementEvent.Element, BooleanSetting> elements = new EnumMap<>(HudElementEvent.Element.class);

    public VanillaHud() {
        super("vanilla_hud", "Vanilla HUD", "Hides parts of Minecraft's own display, for example when a Pulse element shows the same", Category.HUD, "eye-off");
        element(HudElementEvent.Element.HEALTH, "health", "Hide hearts", false);
        element(HudElementEvent.Element.FOOD, "food", "Hide hunger", false);
        element(HudElementEvent.Element.ARMOR, "armor", "Hide armour", true);
        element(HudElementEvent.Element.AIR, "air", "Hide air bubbles", false);
        element(HudElementEvent.Element.EXPERIENCE, "experience", "Hide experience bar", true);
        element(HudElementEvent.Element.HOTBAR, "hotbar", "Hide hotbar", false);
        element(HudElementEvent.Element.MOUNT_HEALTH, "mount", "Hide health of mounts", false);
    }

    private void element(HudElementEvent.Element type, String id, String name, boolean hidden) { elements.put(type, add(new BooleanSetting(id, name, "", hidden))); }

    @SubscribeEvent public void onElement(HudElementEvent event) {
        BooleanSetting hidden = elements.get(event.element);
        if (hidden != null && hidden.on()) event.setCanceled(true);
    }
}
