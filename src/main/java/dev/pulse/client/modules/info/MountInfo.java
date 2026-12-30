package dev.pulse.client.modules.info;

import dev.pulse.client.hud.TextHudModule;
import dev.pulse.client.module.Category;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.passive.EntityHorse;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public final class MountInfo extends TextHudModule {
    public MountInfo() {
        super("mount_info", "Mount Information", "Stats for a ridden horse, boat or minecart", Category.HUD, "box");
    }

    @Override protected List<Line> lines(boolean preview) {
        if (preview && (mc.thePlayer == null || mc.thePlayer.ridingEntity == null)) {
            List<Line> sample = new ArrayList<>(3);
            sample.add(new Line("MOUNT", "Horse"));
            sample.add(new Line("HEALTH", "18.0 / 20"));
            sample.add(new Line("SPEED", "7.2 b/s"));
            sample.add(new Line("JUMP", "2.8 b"));
            return sample;
        }
        if (mc.thePlayer == null || mc.thePlayer.ridingEntity == null) return Collections.emptyList();
        Entity mount = mc.thePlayer.ridingEntity;
        List<Line> lines = new ArrayList<>(4);
        double speed = InfoFormat.horizontalSpeed(mount.posX - mount.prevPosX, 0, mount.posZ - mount.prevPosZ);
        if (mount instanceof EntityHorse) {
            EntityHorse horse = (EntityHorse) mount;
            lines.add(new Line("HEALTH", String.format(Locale.ROOT, "%.1f / %.1f", horse.getHealth(), horse.getMaxHealth())));
            lines.add(new Line("SPEED", String.format(Locale.ROOT, "%.1f b/s", speed)));
            lines.add(new Line("JUMP", String.format(Locale.ROOT, "%.1f b", InfoFormat.horseJumpHeight(horse.getHorseJumpStrength()))));
        } else if (mount instanceof EntityBoat) {
            lines.add(new Line("MOUNT", "Boat"));
            lines.add(new Line("SPEED", String.format(Locale.ROOT, "%.1f b/s", speed)));
        } else if (mount instanceof EntityMinecart) {
            lines.add(new Line("MOUNT", "Minecart"));
            lines.add(new Line("SPEED", String.format(Locale.ROOT, "%.1f b/s", speed)));
        } else {
            return Collections.emptyList();
        }
        return lines;
    }
}
