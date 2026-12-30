package dev.pulse.client.modules.hud;

import dev.pulse.client.hud.HudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.render.Colors;
import dev.pulse.client.render.Gfx;
import dev.pulse.client.render.Theme;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public final class PotionHud extends HudModule {
    private static final float ROW = 22;

    private final BooleanSetting names = add(new BooleanSetting("names", "Effect names", "Show the name next to the icon", true));
    private final NumberSetting warning = add(new NumberSetting("warning", "Expiry warning", "Blink when less time than this is left", 10, 0, 30, 1, " s"));

    private static final List<MobEffectInstance> SAMPLE = new ArrayList<>();
    static {
        SAMPLE.add(new MobEffectInstance(MobEffects.SPEED, 1680, 1));
        SAMPLE.add(new MobEffectInstance(MobEffects.STRENGTH, 420, 0));
    }

    public PotionHud() {
        super("potion_hud", "Potion Effects HUD", "Active potion effects and their remaining time", Category.HUD, "flask-conical", 2, 2, -4, -4);
    }

    @Override public String[] keywords() { return new String[] {"status", "effects"}; }

    private static List<MobEffectInstance> effects(boolean preview) {
        if (mc.player == null || mc.player.getActiveEffects().isEmpty()) return preview ? SAMPLE : Collections.<MobEffectInstance>emptyList();
        List<MobEffectInstance> effects = new ArrayList<>(mc.player.getActiveEffects());
        effects.sort(Comparator.comparingInt((MobEffectInstance effect) -> effect.isInfiniteDuration() ? Integer.MAX_VALUE : effect.getDuration()).reversed());
        return effects;
    }

    @Override public boolean hasContent() { return !effects(false).isEmpty(); }

    private static String name(MobEffectInstance effect) {
        return effect.getEffect().value().getDisplayName().getString() + (effect.getAmplifier() > 0 ? " " + HudFormat.roman(effect.getAmplifier() + 1) : "");
    }

    private static String time(MobEffectInstance effect) { return effect.isInfiniteDuration() ? "**:**" : HudFormat.duration(effect.getDuration() * 50L); }

    @Override public float width(boolean preview) {
        float width = 0;
        for (MobEffectInstance effect : effects(preview)) width = Math.max(width, Math.max(textWidth(time(effect)), names.on() ? textWidth(name(effect)) : 0));
        return width + 32;
    }

    @Override public float height(boolean preview) { return effects(preview).size() * ROW + 4; }

    @Override protected void draw(float partialTicks, boolean preview) {
        float y = 3;
        for (MobEffectInstance effect : effects(preview)) {
            boolean expiring = !effect.isInfiniteDuration() && effect.getDuration() < warning.get() * 20;
            float alpha = expiring ? 0.45f + 0.55f * (float) Math.abs(Math.sin(System.currentTimeMillis() / 200.0)) : 1;
            Gfx.graphics().blitSprite(RenderPipelines.GUI_TEXTURED, Gui.getMobEffectSprite(effect.getEffect()), 4, (int) y + 1, 18, 18);
            if (names.on()) text(name(effect), 27, y, Colors.alpha(textColor.argb(), alpha));
            text(time(effect), 27, y + (names.on() ? 10 : 5), Colors.alpha(expiring ? Theme.DANGER : Theme.TEXT_MUTED, alpha));
            y += ROW;
        }
    }
}
