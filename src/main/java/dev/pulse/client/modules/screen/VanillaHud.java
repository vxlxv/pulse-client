package dev.pulse.client.modules.screen;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.BooleanSetting;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.EnumMap;
import java.util.Map;

public final class VanillaHud extends Module {
    private final Map<RenderGameOverlayEvent.ElementType, BooleanSetting> elements = new EnumMap<>(RenderGameOverlayEvent.ElementType.class);

    public VanillaHud() {
        super("vanilla_hud", "Vanilla HUD", "Hides parts of Minecraft's own display, for example when a Pulse element shows the same", Category.HUD, "eye-off");
        element(RenderGameOverlayEvent.ElementType.HEALTH, "health", "Hide hearts", false);
        element(RenderGameOverlayEvent.ElementType.FOOD, "food", "Hide hunger", false);
        element(RenderGameOverlayEvent.ElementType.ARMOR, "armor", "Hide armour", true);
        element(RenderGameOverlayEvent.ElementType.AIR, "air", "Hide air bubbles", false);
        element(RenderGameOverlayEvent.ElementType.EXPERIENCE, "experience", "Hide experience bar", true);
        element(RenderGameOverlayEvent.ElementType.HOTBAR, "hotbar", "Hide hotbar", false);
        element(RenderGameOverlayEvent.ElementType.HEALTHMOUNT, "mount", "Hide health of mounts", false);
    }

    private void element(RenderGameOverlayEvent.ElementType type, String id, String name, boolean hidden) { elements.put(type, add(new BooleanSetting(id, name, "", hidden))); }

    @SubscribeEvent public void onElement(RenderGameOverlayEvent.Pre event) {
        BooleanSetting hidden = elements.get(event.type);
        if (hidden != null && hidden.on()) event.setCanceled(true);
    }
}
