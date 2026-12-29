package dev.pulse.client.modules.hud;

import dev.pulse.client.hud.TextHudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.setting.ModeSetting;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.Collections;
import java.util.List;

public final class CpsCounter extends TextHudModule {
    private final ModeSetting display = add(new ModeSetting("display", "Display", "Which buttons to count", "Left | Right", "Left", "Right", "Combined"));

    private final ClickCounter left = new ClickCounter();
    private final ClickCounter right = new ClickCounter();

    public CpsCounter() {
        super("cps", "CPS Counter", "Clicks per second for the left and right mouse button", Category.HUD, "mouse-pointer-click", 0, 0, 4, 24);
    }

    @Override public boolean enabledByDefault() { return true; }
    @Override public String[] keywords() { return new String[] {"clicks", "pvp"}; }

    @Override protected void onDisable() {
        left.clear();
        right.clear();
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
    public void onMouse(MouseEvent event) {
        if (!event.buttonstate) return;
        if (event.button == 0) left.click(System.currentTimeMillis());
        else if (event.button == 1) right.click(System.currentTimeMillis());
    }

    @Override protected List<Line> lines(boolean preview) {
        long now = System.currentTimeMillis();
        int l = left.count(now);
        int r = right.count(now);
        String text = display.is("Left") ? String.valueOf(l) : display.is("Right") ? String.valueOf(r)
                : display.is("Combined") ? String.valueOf(l + r) : l + " | " + r;
        return Collections.singletonList(new Line("CPS", text));
    }
}
