package dev.pulse.client.modules.hud;

import dev.pulse.client.hud.TextHudModule;
import dev.pulse.client.module.Category;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.Holder;
import net.minecraft.util.Util;
import net.minecraft.world.level.biome.Biome;

import java.util.Collections;
import java.util.List;

public final class BiomeDisplay extends TextHudModule {
    public BiomeDisplay() {
        super("biome", "Biome Display", "The biome you are standing in", Category.HUD, "trees", 0, 0, 4, 84);
    }

    @Override protected List<Line> lines(boolean preview) {
        if (mc.level == null || mc.player == null) return preview ? Collections.singletonList(new Line("BIOME", "Plains")) : Collections.<Line>emptyList();
        return Collections.singletonList(new Line("BIOME", name(mc.level.getBiome(mc.player.blockPosition()))));
    }

    private static String name(Holder<Biome> biome) {
        return biome.unwrapKey().map(key -> I18n.get(Util.makeDescriptionId("biome", key.identifier()))).orElse("Unknown");
    }
}
