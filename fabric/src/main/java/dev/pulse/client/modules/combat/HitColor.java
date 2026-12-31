package dev.pulse.client.modules.combat;

import dev.pulse.client.event.SubscribeEvent;
import dev.pulse.client.event.TickEvent;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.render.HurtOverlay;
import dev.pulse.client.setting.ColorSetting;
import dev.pulse.client.setting.Setting;
import net.minecraft.client.Minecraft;

public final class HitColor extends Module {
    private static final int VANILLA = 0xB2FF0000;

    private final ColorSetting color = add(new ColorSetting("color", "Colour", "Opacity sets the strength", 0x808B5CFF));

    public HitColor() {
        super("hit_color", "Hit Color", "Changes the red colour of entities that were just hurt", Category.COMBAT, "palette");
    }

    private boolean outdated = true;

    @Override protected void onEnable() { outdated = true; }

    @Override protected void onDisable() { HurtOverlay.paint(VANILLA); }

    @Override protected void onSettingChanged(Setting<?> setting) { outdated = true; }

    /** Not while the game starts, when there is no texture yet. */
    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        if (!outdated || Minecraft.getInstance().getOverlay() != null) return;
        outdated = false;
        HurtOverlay.paint(pixel(color.argb()));
    }

    /** The overlay stores how much of the original stays visible in place of the opacity. */
    static int pixel(int argb) { return 255 - (argb >>> 24) << 24 | argb & 0xFFFFFF; }
}
