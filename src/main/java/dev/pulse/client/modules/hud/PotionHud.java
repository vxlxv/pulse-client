package dev.pulse.client.modules.hud;

import dev.pulse.client.hud.HudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.render.Colors;
import dev.pulse.client.render.Theme;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public final class PotionHud extends HudModule {
    private static final ResourceLocation ICONS = new ResourceLocation("textures/gui/container/inventory.png");
    private static final float ROW = 22;

    private final BooleanSetting names = add(new BooleanSetting("names", "Effect names", "Show the name next to the icon", true));
    private final NumberSetting warning = add(new NumberSetting("warning", "Expiry warning", "Blink when less time than this is left", 10, 0, 30, 1, " s"));

    private static final List<PotionEffect> SAMPLE = new ArrayList<>();
    static {
        SAMPLE.add(new PotionEffect(Potion.moveSpeed.id, 1680, 1));
        SAMPLE.add(new PotionEffect(Potion.damageBoost.id, 420, 0));
    }

    public PotionHud() {
        super("potion_hud", "Potion Effects HUD", "Active potion effects and their remaining time", Category.HUD, "flask-conical", 2, 2, -4, -4);
    }

    @Override public String[] keywords() { return new String[] {"status", "effects"}; }

    private static List<PotionEffect> effects(boolean preview) {
        if (mc.thePlayer == null || mc.thePlayer.getActivePotionEffects().isEmpty()) return preview ? SAMPLE : Collections.<PotionEffect>emptyList();
        List<PotionEffect> effects = new ArrayList<>();
        for (PotionEffect effect : mc.thePlayer.getActivePotionEffects()) {
            int id = effect.getPotionID();
            if (id >= 0 && id < Potion.potionTypes.length && Potion.potionTypes[id] != null) effects.add(effect);
        }
        effects.sort(Comparator.comparingInt(PotionEffect::getDuration).reversed());
        return effects;
    }

    @Override public boolean hasContent() { return !effects(false).isEmpty(); }

    private static String name(PotionEffect effect) {
        return I18n.format(effect.getEffectName()) + (effect.getAmplifier() > 0 ? " " + HudFormat.roman(effect.getAmplifier() + 1) : "");
    }

    private static String time(PotionEffect effect) { return effect.getIsPotionDurationMax() ? "**:**" : HudFormat.duration(effect.getDuration() * 50L); }

    @Override public float width(boolean preview) {
        float width = 0;
        for (PotionEffect effect : effects(preview)) width = Math.max(width, Math.max(textWidth(time(effect)), names.on() ? textWidth(name(effect)) : 0));
        return width + 32;
    }

    @Override public float height(boolean preview) { return effects(preview).size() * ROW + 4; }

    @Override protected void draw(float partialTicks, boolean preview) {
        float y = 3;
        for (PotionEffect effect : effects(preview)) {
            Potion potion = Potion.potionTypes[effect.getPotionID()];
            boolean expiring = effect.getDuration() < warning.get() * 20;
            float alpha = expiring ? 0.45f + 0.55f * (float) Math.abs(Math.sin(System.currentTimeMillis() / 200.0)) : 1;
            if (potion.hasStatusIcon()) {
                int icon = potion.getStatusIconIndex();
                mc.getTextureManager().bindTexture(ICONS);
                GlStateManager.color(1, 1, 1, alpha);
                Gui.drawModalRectWithCustomSizedTexture(4, (int) y + 1, icon % 8 * 18, 198 + icon / 8 * 18, 18, 18, 256, 256);
            }
            if (names.on()) text(name(effect), 27, y, Colors.alpha(textColor.argb(), alpha));
            text(time(effect), 27, y + (names.on() ? 10 : 5), Colors.alpha(expiring ? Theme.DANGER : Theme.TEXT_MUTED, alpha));
            y += ROW;
        }
    }
}
