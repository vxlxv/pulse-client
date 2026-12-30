package dev.pulse.client.modules.hud;

import dev.pulse.client.PulseClient;
import dev.pulse.client.hud.TextHudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.service.Session;
import dev.pulse.client.setting.ModeSetting;

import java.util.Collections;
import java.util.List;

public final class SessionTimer extends TextHudModule {
    private final ModeSetting since = add(new ModeSetting("since", "Count from", "", "Joining the world", "Starting the game"));

    public SessionTimer() {
        super("session_timer", "Session Timer", "How long you have been playing", Category.UTILITY, "timer", 0, 0, 4, 124);
    }

    @Override protected List<Line> lines(boolean preview) {
        Session session = PulseClient.session();
        long start = since.is("Starting the game") || !session.inWorld() ? session.clientStart() : session.joinedAt();
        return Collections.singletonList(new Line("SESSION", HudFormat.duration(System.currentTimeMillis() - start)));
    }
}
