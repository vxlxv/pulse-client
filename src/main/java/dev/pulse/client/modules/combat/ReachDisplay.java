package dev.pulse.client.modules.combat;

import dev.pulse.client.hud.TextHudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.setting.NumberSetting;

import java.util.Collections;
import java.util.List;
import java.util.Locale;

/** Shows the distance of the last attack. The reach itself is the game's own and stays untouched. */
public final class ReachDisplay extends TextHudModule implements HitTracker.Listener {
    private final NumberSetting decimals = add(new NumberSetting("decimals", "Decimals", "", 2, 0, 3, 1));
    private final NumberSetting duration = add(new NumberSetting("duration", "Show for", "", 3, 1, 15, 1, " s"));

    private double distance;
    private long hitAt;

    public ReachDisplay() {
        super("reach_display", "Reach Display", "Distance to the target of your last attack; your reach stays unchanged", Category.COMBAT, "ruler", 1, 1, 0, -30);
    }

    @Override public void onAttack(double measured) {
        distance = measured;
        hitAt = System.currentTimeMillis();
    }

    @Override protected List<Line> lines(boolean preview) {
        boolean live = System.currentTimeMillis() - hitAt < duration.get() * 1000;
        if (!live && !preview) return Collections.<Line>emptyList();
        return Collections.singletonList(new Line("REACH", String.format(Locale.ROOT, "%." + decimals.asInt() + "f", live ? distance : 2.87)));
    }
}
