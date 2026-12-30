package dev.pulse.client.modules.info;

import dev.pulse.client.hud.TextHudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.render.Theme;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LightLayer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class LightLevel extends TextHudModule {
    public LightLevel() {
        super("light_level", "Light Level", "Block and sky light at your feet", Category.HUD, "sun");
    }

    @Override protected List<Line> lines(boolean preview) {
        if (mc.level == null || mc.player == null) {
            return preview ? Collections.singletonList(new Line("LIGHT", "0 / 15", Theme.DANGER)) : Collections.<Line>emptyList();
        }
        BlockPos pos = mc.player.blockPosition();
        int block = mc.level.getBrightness(LightLayer.BLOCK, pos);
        int sky = mc.level.getBrightness(LightLayer.SKY, pos);
        int color = block == 0 ? Theme.DANGER : textColor.argb();
        List<Line> lines = new ArrayList<>(1);
        lines.add(new Line("LIGHT", block + " / " + sky, color));
        return lines;
    }
}
