package dev.pulse.client.modules.info;

import dev.pulse.client.hud.TextHudModule;
import dev.pulse.client.module.Category;
import net.minecraft.client.multiplayer.PlayerInfo;

import java.util.Collections;
import java.util.List;

public final class PlayerCount extends TextHudModule {
    public PlayerCount() {
        super("player_count", "Player Count", "The number of real entries in the tab list", Category.HUD, "users");
    }

    @Override protected List<Line> lines(boolean preview) {
        if (mc.level == null || mc.player == null || mc.getConnection() == null) {
            return preview ? Collections.singletonList(new Line("PLAYERS", "24")) : Collections.<Line>emptyList();
        }
        int count = 0;
        for (PlayerInfo info : mc.getConnection().getOnlinePlayers()) {
            if (info == null || info.getProfile() == null) continue;
            String name = info.getProfile().name();
            if (name != null && !name.trim().isEmpty()) count++;
        }
        return Collections.singletonList(new Line("PLAYERS", String.valueOf(count)));
    }
}
