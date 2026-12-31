package dev.pulse.client.modules.track;

import dev.pulse.client.hud.HudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.Theme;
import dev.pulse.client.service.Privacy;
import net.minecraft.util.BlockPos;

import java.util.Collections;
import java.util.List;

public final class SpawnCompass extends HudModule {
    public SpawnCompass() {
        super("spawn_compass", "Spawn Compass", "An arrow and distance to world spawn relative to your view", Category.HUD, "compass");
    }

    @Override public boolean hasContent() {
        return mc.thePlayer != null && mc.theWorld != null && mc.theWorld.provider.getDimensionId() == 0
                && !Privacy.get().hideCoordinates();
    }

    @Override public float width(boolean preview) { return 54; }
    @Override public float height(boolean preview) { return 54; }

    @Override protected void draw(float partialTicks, boolean preview) {
        boolean sample = preview && (mc.thePlayer == null || Privacy.get().hideCoordinates());
        if (!sample && !hasContent()) return;
        double px = sample ? 128 : mc.thePlayer.posX;
        double pz = sample ? -256 : mc.thePlayer.posZ;
        float yaw = sample ? 45 : mc.thePlayer.rotationYaw;
        BlockPos spawn = sample ? new BlockPos(0, 64, 0) : mc.theWorld.getSpawnPoint();
        double dx = spawn.getX() - px;
        double dz = spawn.getZ() - pz;
        double distance = Math.sqrt(dx * dx + dz * dz);
        double rad = Math.toRadians(TrackFormat.turnTo(yaw, dx, dz));
        float cx = 27;
        float cy = 22;
        float tipX = cx + (float) Math.sin(rad) * 16;
        float tipY = cy - (float) Math.cos(rad) * 16;
        Render2D.line(2 * cx - tipX, 2 * cy - tipY, tipX, tipY, 2, Theme.secondary());
        Render2D.line(tipX, tipY, tipX - (float) Math.sin(rad - 0.6) * 7, tipY + (float) Math.cos(rad - 0.6) * 7, 2, Theme.secondary());
        Render2D.line(tipX, tipY, tipX - (float) Math.sin(rad + 0.6) * 7, tipY + (float) Math.cos(rad + 0.6) * 7, 2, Theme.secondary());
        smallText(TrackFormat.distance(distance), cx, 44, textColor.argb());
    }
}
