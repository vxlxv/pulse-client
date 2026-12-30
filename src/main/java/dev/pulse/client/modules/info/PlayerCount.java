package dev.pulse.client.modules.info;

import dev.pulse.client.hud.TextHudModule;
import dev.pulse.client.module.Category;
import net.minecraft.client.network.NetworkPlayerInfo;

import java.util.Collections;
import java.util.List;

public final class PlayerCount extends TextHudModule {
    public PlayerCount() {
        super("player_count", "Player Count", "The number of real entries in the tab list", Category.HUD, "users");
    }

    @Override protected List<Line> lines(boolean preview) {
        if (mc.theWorld == null || mc.thePlayer == null || mc.getNetHandler() == null) {
            return preview ? Collections.singletonList(new Line("PLAYERS", "24")) : Collections.<Line>emptyList();
        }
        int count = 0;
        for (NetworkPlayerInfo info : mc.getNetHandler().getPlayerInfoMap()) {
            if (info == null || info.getGameProfile() == null) continue;
            String name = info.getGameProfile().getName();
            if (name != null && !name.trim().isEmpty()) count++;
        }
        return Collections.singletonList(new Line("PLAYERS", String.valueOf(count)));
    }
}
