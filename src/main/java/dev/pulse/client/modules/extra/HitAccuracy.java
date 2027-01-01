package dev.pulse.client.modules.extra;

import net.minecraftforge.fml.common.eventhandler.EventPriority;
import dev.pulse.client.hud.TextHudModule;
import dev.pulse.client.module.Category;
import net.minecraft.util.MovingObjectPosition;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.Collections;
import java.util.List;

public final class HitAccuracy extends TextHudModule {
    private final HitAccuracyLogic accuracy = new HitAccuracyLogic();

    public HitAccuracy() {
        super("hit_accuracy", "Hit Accuracy", "How many of your attack clicks hit something. Mining does not count", Category.HUD, "crosshair");
    }

    @Override protected void onEnable() { accuracy.reset(); }
    @Override protected void onDisable() { accuracy.reset(); }

    @SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
    public void onMouse(MouseEvent event) {
        if (!event.buttonstate || event.button != 0 || mc.currentScreen != null || mc.theWorld == null) return;
        if (mc.objectMouseOver != null && mc.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) return;
        accuracy.click();
    }

    @SubscribeEvent public void onAttack(AttackEntityEvent event) {
        if (event.entityPlayer == mc.thePlayer) accuracy.hit();
    }

    @Override protected List<Line> lines(boolean preview) {
        if (preview) return Collections.singletonList(new Line("ACCURACY", "75%  3 / 4"));
        if (accuracy.clicks() == 0) return Collections.singletonList(new Line("ACCURACY", "-"));
        String value = HitAccuracyLogic.percent(accuracy.hits(), accuracy.clicks()) + "%  "
                + accuracy.hits() + " / " + accuracy.clicks();
        return Collections.singletonList(new Line("ACCURACY", value));
    }
}
