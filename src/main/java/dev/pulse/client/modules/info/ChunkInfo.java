package dev.pulse.client.modules.info;

import dev.pulse.client.hud.TextHudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.service.Privacy;
import net.minecraft.util.MathHelper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ChunkInfo extends TextHudModule {
    public ChunkInfo() {
        super("chunk_info", "Chunk Information", "Your position inside and coordinates of the chunk", Category.HUD, "box");
    }

    @Override protected List<Line> lines(boolean preview) {
        if (Privacy.get().hideCoordinates()) return Collections.emptyList();
        if (mc.thePlayer == null) {
            return preview ? sample() : Collections.<Line>emptyList();
        }
        int x = MathHelper.floor_double(mc.thePlayer.posX);
        int z = MathHelper.floor_double(mc.thePlayer.posZ);
        List<Line> lines = new ArrayList<>(2);
        lines.add(new Line("CHUNK", InfoFormat.chunkCoordinate(x) + ", " + InfoFormat.chunkCoordinate(z)));
        lines.add(new Line("POS", InfoFormat.chunkPosition(x) + ", " + InfoFormat.chunkPosition(z)));
        return lines;
    }

    private List<Line> sample() {
        List<Line> lines = new ArrayList<>(2);
        lines.add(new Line("CHUNK", "8, -16"));
        lines.add(new Line("POS", "5, 7"));
        return lines;
    }
}
