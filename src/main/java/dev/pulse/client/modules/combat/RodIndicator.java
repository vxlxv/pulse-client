package dev.pulse.client.modules.combat;

import dev.pulse.client.hud.HudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.render.Fonts;
import dev.pulse.client.render.Theme;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.ColorSetting;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.Locale;

public final class RodIndicator extends HudModule {
    private final BooleanSetting showDistance = add(new BooleanSetting("showDistance", "Show distance", "", true));
    private final BooleanSetting showTime = add(new BooleanSetting("showTime", "Show time", "Time since the cast", false));
    private final ColorSetting hookedColor = add(new ColorSetting("hookedColor", "Colour when hooked", "Something is on the hook", Theme.SUCCESS));

    private long castAt;
    private EntityFishHook known;

    public RodIndicator() {
        super("rod_indicator", "Rod Cast Indicator", "Shows whether your fishing rod is cast, how far, and if it caught something", Category.COMBAT, "fish", 1, 1, -58, 0);
    }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        EntityFishHook hook = hook();
        if (hook != known && hook != null) castAt = System.currentTimeMillis();
        known = hook;
    }

    private static EntityFishHook hook() { return mc.thePlayer == null ? null : mc.thePlayer.fishEntity; }

    @Override public boolean hasContent() { return hook() != null; }

    private String label() {
        EntityFishHook hook = hook();
        String label = "Cast";
        if (showDistance.on()) label = String.format(Locale.ROOT, "%.1f m", hook == null ? 7.4 : hook.getDistanceToEntity(mc.thePlayer));
        if (showTime.on()) label += String.format(Locale.ROOT, "  %.1f s", hook == null ? 1.2 : (System.currentTimeMillis() - castAt) / 1000.0);
        return label;
    }

    @Override public float width(boolean preview) { return textWidth(label()) + 22; }
    @Override public float height(boolean preview) { return 16; }

    @Override protected void draw(float partialTicks, boolean preview) {
        EntityFishHook hook = hook();
        int color = hook != null && hook.caughtEntity != null ? hookedColor.argb() : textColor.argb();
        Fonts.icon("fish", 5, 3, 10, color);
        text(label(), 17, 3, color);
    }
}
