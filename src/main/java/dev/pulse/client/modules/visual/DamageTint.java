package dev.pulse.client.modules.visual;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.render.Colors;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.ColorSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public final class DamageTint extends Module {
    private final ColorSetting color = add(new ColorSetting("color", "Colour", "", 0xB0FF2040));
    private final BooleanSetting onHurt = add(new BooleanSetting("onHurt", "When hurt", "", true));
    private final BooleanSetting lowHealth = add(new BooleanSetting("lowHealth", "At low health", "Gets stronger the fewer hearts are left", true));
    private final NumberSetting threshold = add(new NumberSetting("threshold", "Low health from", "", 3, 1, 9, 0.5, " hearts"), lowHealth::on);

    public DamageTint() {
        super("damage_tint", "Damage Tint", "Tints the edges of the screen when you are hurt or low on health", Category.VISUAL, "droplet");
    }

    /** 0 is no tint, 1 the full colour. */
    static float strength(float hurt, float hearts, float threshold) {
        float low = hearts < threshold ? 1 - Math.max(0, hearts) / threshold : 0;
        return Math.min(1, Math.max(hurt, low));
    }

    @SubscribeEvent(priority = EventPriority.HIGH) public void onOverlay(RenderGameOverlayEvent.Post event) {
        EntityPlayerSP player = Minecraft.getMinecraft().thePlayer;
        if (event.type != RenderGameOverlayEvent.ElementType.ALL || player == null || player.capabilities.isCreativeMode) return;
        float hurt = onHurt.on() && player.maxHurtTime > 0 ? Math.max(0, player.hurtTime - event.partialTicks) / player.maxHurtTime : 0;
        float strength = strength(hurt, player.getHealth() / 2, lowHealth.on() ? threshold.asFloat() : 0);
        if (strength <= 0) return;
        float w = event.resolution.getScaledWidth();
        float h = event.resolution.getScaledHeight();
        int edge = Colors.alpha(color.argb(), strength);
        int clear = Colors.withAlpha(edge, 0);
        Render2D.setPixelScale(event.resolution.getScaleFactor());
        Render2D.horizontalGradient(0, 0, w / 4, h, 0, edge, clear);
        Render2D.horizontalGradient(w * 3 / 4, 0, w / 4, h, 0, clear, edge);
        Render2D.verticalGradient(0, 0, w, h / 4, 0, edge, clear);
        Render2D.verticalGradient(0, h * 3 / 4, w, h / 4, 0, clear, edge);
    }
}
