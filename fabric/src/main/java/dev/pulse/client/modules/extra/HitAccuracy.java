package dev.pulse.client.modules.extra;

import dev.pulse.client.event.AttackEntityEvent;
import dev.pulse.client.event.MouseEvent;
import dev.pulse.client.event.SubscribeEvent;
import dev.pulse.client.hud.TextHudModule;
import dev.pulse.client.module.Category;
import net.minecraft.world.phys.HitResult;

import java.util.Collections;
import java.util.List;

public final class HitAccuracy extends TextHudModule {
    private final HitAccuracyLogic accuracy = new HitAccuracyLogic();

    public HitAccuracy() {
        super("hit_accuracy", "Hit Accuracy", "How many of your attack clicks hit something. Mining does not count", Category.HUD, "crosshair");
    }

    @Override protected void onEnable() { accuracy.reset(); }
    @Override protected void onDisable() { accuracy.reset(); }

    @SubscribeEvent public void onMouse(MouseEvent event) {
        if (!event.buttonstate || event.button != 0 || mc.screen != null || mc.level == null) return;
        // Looking at nothing is a block result too, of the type MISS.
        if (mc.hitResult != null && mc.hitResult.getType() == HitResult.Type.BLOCK) return;
        accuracy.click();
    }

    @SubscribeEvent public void onAttack(AttackEntityEvent event) {
        accuracy.hit();
    }

    @Override protected List<Line> lines(boolean preview) {
        if (preview) return Collections.singletonList(new Line("ACCURACY", "75%  3 / 4"));
        if (accuracy.clicks() == 0) return Collections.singletonList(new Line("ACCURACY", "-"));
        String value = HitAccuracyLogic.percent(accuracy.hits(), accuracy.clicks()) + "%  "
                + accuracy.hits() + " / " + accuracy.clicks();
        return Collections.singletonList(new Line("ACCURACY", value));
    }
}
