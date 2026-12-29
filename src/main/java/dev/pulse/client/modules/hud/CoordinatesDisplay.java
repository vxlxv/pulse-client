package dev.pulse.client.modules.hud;

import dev.pulse.client.hud.TextHudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.service.Privacy;
import dev.pulse.client.setting.BooleanSetting;
import net.minecraft.util.MathHelper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class CoordinatesDisplay extends TextHudModule {
    private final BooleanSetting decimals = add(new BooleanSetting("decimals", "Decimals", "Show one decimal place", false));
    private final BooleanSetting stacked = add(new BooleanSetting("stacked", "One line per axis", "Show X, Y and Z below each other", false));
    private final BooleanSetting chunk = add(new BooleanSetting("chunk", "Chunk", "Show the chunk and the position inside it", false));

    public CoordinatesDisplay() {
        super("coordinates", "Coordinates", "Your X, Y and Z position", Category.HUD, "map-pin", 0, 0, 4, 64);
    }

    @Override public String[] keywords() { return new String[] {"xyz", "position"}; }

    @Override protected List<Line> lines(boolean preview) {
        boolean sample = preview && (mc.thePlayer == null || Privacy.get().hideCoordinates());
        if (!sample && (mc.thePlayer == null || Privacy.get().hideCoordinates())) return Collections.emptyList();
        double x = sample ? 128 : mc.thePlayer.posX;
        double y = sample ? 64 : mc.thePlayer.posY;
        double z = sample ? -256 : mc.thePlayer.posZ;
        List<Line> lines = new ArrayList<>(4);
        if (stacked.on()) {
            lines.add(new Line("X", format(x)));
            lines.add(new Line("Y", format(y)));
            lines.add(new Line("Z", format(z)));
        } else {
            lines.add(new Line("XYZ", format(x) + ", " + format(y) + ", " + format(z)));
        }
        if (chunk.on()) {
            int bx = MathHelper.floor_double(x);
            int bz = MathHelper.floor_double(z);
            lines.add(new Line("CHUNK", (bx >> 4) + ", " + (bz >> 4) + "  (" + (bx & 15) + ", " + (bz & 15) + ")"));
        }
        return lines;
    }

    private String format(double value) { return decimals.on() ? HudFormat.decimal(value) : String.valueOf(MathHelper.floor_double(value)); }
}
