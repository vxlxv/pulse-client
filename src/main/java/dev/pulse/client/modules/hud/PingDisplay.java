package dev.pulse.client.modules.hud;

import dev.pulse.client.hud.TextHudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.render.Theme;
import dev.pulse.client.setting.BooleanSetting;
import net.minecraft.client.network.NetworkPlayerInfo;

import java.util.Collections;
import java.util.List;

public final class PingDisplay extends TextHudModule {
    private final BooleanSetting colored = add(new BooleanSetting("colored", "Colour by quality", "Green, amber or red depending on latency", true));

    public PingDisplay() {
        super("ping", "Ping Display", "Network latency to the current server", Category.HUD, "wifi", 0, 0, 4, 44);
    }

    @Override public String[] keywords() { return new String[] {"latency", "ms"}; }

    /** Empty in singleplayer, and until the server has reported a latency. */
    @Override protected List<Line> lines(boolean preview) {
        int ping = preview ? 24 : measured();
        if (ping <= 0) return Collections.emptyList();
        int color = !colored.on() ? 0 : ping < 80 ? Theme.SUCCESS : ping < 180 ? Theme.WARNING : Theme.DANGER;
        return Collections.singletonList(new Line("PING", ping + " ms", color));
    }

    private static int measured() {
        if (mc.thePlayer == null || mc.isSingleplayer()) return 0;
        NetworkPlayerInfo info = mc.thePlayer.sendQueue.getPlayerInfo(mc.thePlayer.getUniqueID());
        return info == null ? 0 : info.getResponseTime();
    }
}
