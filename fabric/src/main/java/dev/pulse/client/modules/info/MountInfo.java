package dev.pulse.client.modules.info;

import dev.pulse.client.hud.TextHudModule;
import dev.pulse.client.module.Category;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public final class MountInfo extends TextHudModule {
    public MountInfo() {
        super("mount_info", "Mount Information", "Stats for a ridden horse, boat or minecart", Category.HUD, "box");
    }

    @Override protected List<Line> lines(boolean preview) {
        if (preview && (mc.player == null || mc.player.getVehicle() == null)) {
            List<Line> sample = new ArrayList<>(3);
            sample.add(new Line("MOUNT", "Horse"));
            sample.add(new Line("HEALTH", "18.0 / 20"));
            sample.add(new Line("SPEED", "7.2 b/s"));
            sample.add(new Line("JUMP", "2.8 b"));
            return sample;
        }
        if (mc.player == null || mc.player.getVehicle() == null) return Collections.emptyList();
        Entity mount = mc.player.getVehicle();
        List<Line> lines = new ArrayList<>(4);
        double speed = InfoFormat.horizontalSpeed(mount.getX() - mount.xo, 0, mount.getZ() - mount.zo);
        if (mount instanceof AbstractHorse) {
            AbstractHorse horse = (AbstractHorse) mount;
            lines.add(new Line("HEALTH", String.format(Locale.ROOT, "%.1f / %.1f", horse.getHealth(), horse.getMaxHealth())));
            lines.add(new Line("SPEED", String.format(Locale.ROOT, "%.1f b/s", speed)));
            lines.add(new Line("JUMP", String.format(Locale.ROOT, "%.1f b", InfoFormat.horseJumpHeight(horse.getAttributeValue(Attributes.JUMP_STRENGTH)))));
        } else if (mount instanceof AbstractBoat) {
            lines.add(new Line("MOUNT", "Boat"));
            lines.add(new Line("SPEED", String.format(Locale.ROOT, "%.1f b/s", speed)));
        } else if (mount instanceof AbstractMinecart) {
            lines.add(new Line("MOUNT", "Minecart"));
            lines.add(new Line("SPEED", String.format(Locale.ROOT, "%.1f b/s", speed)));
        } else {
            return Collections.emptyList();
        }
        return lines;
    }
}
