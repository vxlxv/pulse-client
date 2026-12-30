package dev.pulse.client.modules.combat;

import dev.pulse.client.hud.TextHudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.world.entity.Entity;

import java.util.Collections;
import java.util.List;

public final class ComboCounter extends TextHudModule implements HitTracker.Listener {
    private final NumberSetting timeout = add(new NumberSetting("timeout", "Ends after", "Time without a hit", 3, 1, 10, 0.5, " s"));
    private final NumberSetting minimum = add(new NumberSetting("minimum", "Show from", "", 2, 1, 5, 1, " hits"));
    private final BooleanSetting showBest = add(new BooleanSetting("showBest", "Show best combo", "Since the game started", false));

    private final ComboState combo = new ComboState();

    public ComboCounter() {
        super("combo_counter", "Combo Counter", "Counts your hits in a row until you are hit yourself", Category.COMBAT, "zap", 1, 1, 0, -50);
    }

    @Override protected void onDisable() { combo.end(); }
    @Override public void onHit(Entity target) { combo.hit(System.currentTimeMillis()); }
    @Override public void onHurt() { combo.end(); }

    @Override protected List<Line> lines(boolean preview) {
        int count = combo.count(System.currentTimeMillis(), (long) (timeout.get() * 1000));
        if (count < minimum.asInt()) {
            if (!preview) return Collections.<Line>emptyList();
            count = 5;
        }
        return Collections.singletonList(new Line("COMBO", showBest.on() ? count + "  best " + Math.max(count, combo.best()) : String.valueOf(count)));
    }
}
