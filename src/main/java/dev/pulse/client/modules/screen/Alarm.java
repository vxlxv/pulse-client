package dev.pulse.client.modules.screen;

import java.util.List;


/** Reports once when something becomes true, and again only after it was false. */
final class Alarm {
    private boolean raised;

    boolean update(boolean active) {
        boolean starts = active && !raised;
        raised = active;
        return starts;
    }
}
