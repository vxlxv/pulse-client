package dev.pulse.client.modules.chat;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.render.Gfx;
import dev.pulse.client.render.ScaledResolution;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.NumberSetting;

public final class BarsModule extends Module {
    private static BarsModule instance;

    private final BooleanSetting showBoss = add(new BooleanSetting("showBoss", "Boss bar", "Show the boss bar", true));
    private final NumberSetting bossScale = add(new NumberSetting("bossScale", "Boss bar scale", "", 1, 0.5, 2, 0.05, "x"), showBoss::on);
    private final NumberSetting bossOffset = add(new NumberSetting("bossOffset", "Boss bar offset", "Distance from its usual place", 0, 0, 200, 1, " px"), showBoss::on);
    private final BooleanSetting showAction = add(new BooleanSetting("showAction", "Action bar", "Show the message line above the hotbar", true));
    private final NumberSetting actionScale = add(new NumberSetting("actionScale", "Action bar scale", "", 1, 0.5, 2, 0.05, "x"), showAction::on);
    private final NumberSetting actionOffset = add(new NumberSetting("actionOffset", "Action bar offset", "Moves it up", 0, 0, 200, 1, " px"), showAction::on);

    public BarsModule() {
        super("bars", "Boss Bar and Action Bar", "Hide, move or scale the boss bar and the action bar", Category.HUD, "rectangle-ellipsis");
        instance = this;
    }

    public static BarsModule active() { return instance != null && instance.isEnabled() ? instance : null; }

    /** Returns false when the boss bar is hidden. Otherwise the caller must pop the matrix afterwards. */
    public boolean beginBossBar() {
        if (!showBoss.on()) return false;
        push(new ScaledResolution().getScaledWidth() / 2f, 2, bossScale.asFloat(), bossOffset.asFloat());
        return true;
    }

    /** Returns false when the action bar is hidden. Otherwise the caller must pop the matrix afterwards. */
    public boolean beginActionBar() {
        if (!showAction.on()) return false;
        ScaledResolution resolution = new ScaledResolution();
        push(resolution.getScaledWidth() / 2f, resolution.getScaledHeight() - 68, actionScale.asFloat(), -actionOffset.asFloat());
        return true;
    }

    private static void push(float pivotX, float pivotY, float scale, float offsetY) {
        Gfx.push();
        Gfx.translate(pivotX, pivotY + offsetY);
        Gfx.scale(scale, scale);
        Gfx.translate(-pivotX, -pivotY);
    }
}
