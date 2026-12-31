package dev.pulse.client.modules.track;

import dev.pulse.client.hud.TextHudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.service.Privacy;
import net.minecraft.util.Mth;

import java.util.Collections;
import java.util.List;

public final class PortalCoordinates extends TextHudModule {
    public PortalCoordinates() {
        super("portal_coordinates", "Portal Coordinates", "The matching Nether or Overworld coordinates", Category.HUD, "flame-kindling");
    }

    @Override protected List<Line> lines(boolean preview) {
        boolean sample = preview && (mc.player == null || Privacy.get().hideCoordinates());
        if (!sample && (mc.player == null || mc.level == null || Privacy.get().hideCoordinates())) return Collections.emptyList();
        String dimension = sample ? "minecraft:overworld" : mc.level.dimension().identifier().toString();
        int x = sample ? 128 : Mth.floor(mc.player.getX());
        int z = sample ? -256 : Mth.floor(mc.player.getZ());
        if ("minecraft:overworld".equals(dimension)) return Collections.singletonList(new Line("NETHER", PortalLogic.format(PortalLogic.toNether(x), PortalLogic.toNether(z))));
        if ("minecraft:the_nether".equals(dimension)) return Collections.singletonList(new Line("OVERWORLD", PortalLogic.format(PortalLogic.toOverworld(x), PortalLogic.toOverworld(z))));
        return Collections.emptyList();
    }
}
