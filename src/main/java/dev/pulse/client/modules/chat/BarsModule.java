package dev.pulse.client.modules.chat;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public final class BarsModule extends Module {
    private static BarsModule instance;

    private final BooleanSetting showBoss = add(new BooleanSetting("showBoss", "Boss bar", "Show the boss bar", true));
    private final NumberSetting bossScale = add(new NumberSetting("bossScale", "Boss bar scale", "", 1, 0.5, 2, 0.05, "x"), showBoss::on);
    private final NumberSetting bossOffset = add(new NumberSetting("bossOffset", "Boss bar offset", "Distance from its usual place", 0, 0, 200, 1, " px"), showBoss::on);
    private final BooleanSetting showAction = add(new BooleanSetting("showAction", "Action bar", "Show the message line above the hotbar", true));
    private final NumberSetting actionScale = add(new NumberSetting("actionScale", "Action bar scale", "", 1, 0.5, 2, 0.05, "x"), showAction::on);
    private final NumberSetting actionOffset = add(new NumberSetting("actionOffset", "Action bar offset", "Moves it up", 0, 0, 200, 1, " px"), showAction::on);

    private boolean bossPushed;

    public BarsModule() {
        super("bars", "Boss Bar and Action Bar", "Hide, move or scale the boss bar and the action bar", Category.HUD, "rectangle-ellipsis");
        instance = this;
    }

    public static BarsModule active() { return instance != null && instance.isEnabled() ? instance : null; }

    /** Runs last, so the matrix is only pushed when no other mod cancelled the bar. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void beforeBossBar(RenderGameOverlayEvent.Pre event) {
        if (event.type != RenderGameOverlayEvent.ElementType.BOSSHEALTH) return;
        if (!showBoss.on()) {
            event.setCanceled(true);
            return;
        }
        push(event.resolution.getScaledWidth() / 2f, 2, bossScale.asFloat(), bossOffset.asFloat());
        bossPushed = true;
    }

    @SubscribeEvent public void afterBossBar(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.BOSSHEALTH || !bossPushed) return;
        bossPushed = false;
        GlStateManager.popMatrix();
    }

    /** Returns false when the action bar is hidden. Otherwise the caller must pop the matrix afterwards. */
    public boolean beginActionBar() {
        if (!showAction.on()) return false;
        ScaledResolution resolution = new ScaledResolution(Minecraft.getMinecraft());
        push(resolution.getScaledWidth() / 2f, resolution.getScaledHeight() - 68, actionScale.asFloat(), -actionOffset.asFloat());
        return true;
    }

    private static void push(float pivotX, float pivotY, float scale, float offsetY) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(pivotX, pivotY + offsetY, 0);
        GlStateManager.scale(scale, scale, 1);
        GlStateManager.translate(-pivotX, -pivotY, 0);
    }
}
