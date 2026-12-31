package dev.pulse.client.modules.track;

import dev.pulse.client.hud.TextHudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.service.Privacy;
import net.minecraft.util.MathHelper;

import java.util.Collections;
import java.util.List;

public final class PortalCoordinates extends TextHudModule {
    public PortalCoordinates() {
        super("portal_coordinates", "Portal Coordinates", "The matching Nether or Overworld coordinates", Category.HUD, "flame-kindling");
    }

    @Override protected List<Line> lines(boolean preview) {
        boolean sample = preview && (mc.thePlayer == null || Privacy.get().hideCoordinates());
        if (!sample && (mc.thePlayer == null || mc.theWorld == null || Privacy.get().hideCoordinates())) return Collections.emptyList();
        int dimension = sample ? 0 : mc.thePlayer.dimension;
        int x = sample ? 128 : MathHelper.floor_double(mc.thePlayer.posX);
        int z = sample ? -256 : MathHelper.floor_double(mc.thePlayer.posZ);
        if (dimension == 0) return Collections.singletonList(new Line("NETHER", PortalLogic.format(PortalLogic.toNether(x), PortalLogic.toNether(z))));
        if (dimension == -1) return Collections.singletonList(new Line("OVERWORLD", PortalLogic.format(PortalLogic.toOverworld(x), PortalLogic.toOverworld(z))));
        return Collections.emptyList();
    }
}
