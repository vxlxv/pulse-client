package dev.pulse.client.modules.hud;

import dev.pulse.client.hud.TextHudModule;
import dev.pulse.client.module.Category;
import net.minecraft.util.BlockPos;

import java.util.Collections;
import java.util.List;

public final class BiomeDisplay extends TextHudModule {
    public BiomeDisplay() {
        super("biome", "Biome Display", "The biome you are standing in", Category.HUD, "trees", 0, 0, 4, 84);
    }

    @Override protected List<Line> lines(boolean preview) {
        if (mc.theWorld == null || mc.thePlayer == null) return preview ? Collections.singletonList(new Line("BIOME", "Plains")) : Collections.<Line>emptyList();
        return Collections.singletonList(new Line("BIOME", mc.theWorld.getBiomeGenForCoords(new BlockPos(mc.thePlayer)).biomeName));
    }
}
