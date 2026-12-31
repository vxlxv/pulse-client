package dev.pulse.client.modules.track;

import dev.pulse.client.event.SubscribeEvent;
import dev.pulse.client.event.TickEvent;
import dev.pulse.client.hud.TextHudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.setting.BooleanSetting;
import net.minecraft.client.multiplayer.ClientLevel;

import java.util.ArrayList;
import java.util.List;

public final class DistanceTravelled extends TextHudModule {
    private final BooleanSetting foot = add(new BooleanSetting("foot", "On foot", "Show distance travelled while walking or sprinting", true));
    private final BooleanSetting air = add(new BooleanSetting("air", "In air", "Show distance travelled in the air or flying", true));
    private final BooleanSetting swim = add(new BooleanSetting("swimming", "Swimming", "Show distance travelled while swimming", true));
    private final BooleanSetting ride = add(new BooleanSetting("riding", "Riding", "Show distance travelled while riding", true));
    private final BooleanSetting sum = add(new BooleanSetting("total", "Total", "Show the sum of all movement", true));
    private final DistanceLogic logic = new DistanceLogic();
    private double lastX;
    private double lastY;
    private double lastZ;
    private ClientLevel lastWorld;

    public DistanceTravelled() {
        super("distance_travelled", "Distance Travelled", "Blocks moved in this session, split by movement type", Category.HUD, "footprints");
    }

    @Override protected void onEnable() {
        logic.clear();
        lastWorld = mc.level;
        lastX = mc.player == null ? 0 : mc.player.getX();
        lastY = mc.player == null ? 0 : mc.player.getY();
        lastZ = mc.player == null ? 0 : mc.player.getZ();
    }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || mc.player == null || mc.level == null) return;
        double x = mc.player.getX();
        double y = mc.player.getY();
        double z = mc.player.getZ();
        if (lastWorld == mc.level) {
            double dx = x - lastX;
            double dy = y - lastY;
            double dz = z - lastZ;
            if (!DistanceLogic.isTeleport(dx, dy, dz)) {
                double blocks = Math.sqrt(dx * dx + dy * dy + dz * dz);
                int category;
                if (mc.player.isPassenger()) category = 3;
                else if (mc.player.isInWater() || mc.player.isSwimming()) category = 2;
                else if (!mc.player.onGround() || mc.player.isFallFlying() || mc.player.getAbilities().flying) category = 1;
                else category = 0;
                logic.add(category, blocks);
            }
        }
        lastWorld = mc.level;
        lastX = x;
        lastY = y;
        lastZ = z;
    }

    @Override protected List<Line> lines(boolean preview) {
        if (preview) {
            List<Line> lines = new ArrayList<>();
            if (foot.on()) lines.add(new Line("FOOT", "245m"));
            if (air.on()) lines.add(new Line("AIR", "320m"));
            if (swim.on()) lines.add(new Line("SWIM", "125m"));
            if (ride.on()) lines.add(new Line("RIDE", "1.25km"));
            if (sum.on()) lines.add(new Line("TOTAL", "1.94km"));
            return lines;
        }
        List<Line> lines = new ArrayList<>(5);
        if (foot.on()) lines.add(new Line("FOOT", TrackFormat.distance(logic.foot())));
        if (air.on()) lines.add(new Line("AIR", TrackFormat.distance(logic.air())));
        if (swim.on()) lines.add(new Line("SWIM", TrackFormat.distance(logic.swim())));
        if (ride.on()) lines.add(new Line("RIDE", TrackFormat.distance(logic.ride())));
        if (sum.on()) lines.add(new Line("TOTAL", TrackFormat.distance(logic.total())));
        return lines;
    }
}
