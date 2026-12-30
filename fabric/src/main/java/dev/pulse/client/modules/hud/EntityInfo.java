package dev.pulse.client.modules.hud;

import dev.pulse.client.hud.HudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.render.Colors;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.Theme;
import dev.pulse.client.service.Privacy;
import dev.pulse.client.setting.BooleanSetting;
import net.minecraft.ChatFormatting;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** Uses the game's own crosshair target, so it never works beyond normal reach or through walls. */
public final class EntityInfo extends HudModule {
    private final BooleanSetting health = add(new BooleanSetting("health", "Health", "Show the health the server sent for the entity", true));
    private final BooleanSetting distance = add(new BooleanSetting("distance", "Distance", "", true));

    public EntityInfo() {
        super("entity_info", "Entity Information", "Name, health and distance of the entity you are looking at", Category.HUD, "scan-eye", 1, 0, 0, 36);
    }

    @Override public String[] keywords() { return new String[] {"target", "mob"}; }

    private static LivingEntity target() {
        Entity entity = mc.crosshairPickEntity;
        if (!(entity instanceof LivingEntity) || mc.player == null || entity.isInvisibleTo(mc.player)) return null;
        return (LivingEntity) entity;
    }

    @Override public boolean hasContent() { return target() != null; }

    private static String name(LivingEntity target) {
        if (target == null) return "Zombie";
        String name = ChatFormatting.stripFormatting(target.getName().getString());
        return target instanceof Player ? Privacy.get().playerName(name) : Privacy.get().text(name);
    }

    private String details(LivingEntity target) {
        StringBuilder text = new StringBuilder();
        if (health.on()) text.append(target == null ? "14.0 / 20" : HudFormat.decimal(target.getHealth()) + " / " + Math.round(target.getMaxHealth())).append(" HP");
        if (distance.on()) text.append(text.length() > 0 ? "   " : "").append(target == null ? "2.4" : HudFormat.decimal(mc.player.distanceTo(target))).append(" m");
        return text.toString();
    }

    @Override public float width(boolean preview) {
        LivingEntity target = target();
        return Math.max(80, Math.max(textWidth(name(target)), textWidth(details(target))) + 14);
    }

    @Override public float height(boolean preview) { return health.on() ? 33 : 27; }

    @Override protected void draw(float partialTicks, boolean preview) {
        LivingEntity target = target();
        text(name(target), 7, 3, textColor.argb());
        text(details(target), 7, 14, Theme.TEXT_MUTED);
        if (!health.on()) return;
        float w = width(preview) - 14;
        float fraction = target == null ? 0.7f : Math.max(0, Math.min(1, target.getHealth() / Math.max(1, target.getMaxHealth())));
        Render2D.rounded(7, 27, w, 2.5f, 1.25f, 0x60000000);
        if (fraction > 0) Render2D.rounded(7, 27, Math.max(2.5f, w * fraction), 2.5f, 1.25f, Colors.mix(Theme.DANGER, Theme.SUCCESS, fraction));
    }
}
