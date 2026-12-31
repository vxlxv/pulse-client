package dev.pulse.client.modules.track;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/** Local-calendar helpers for play-time storage. */
final class MidnightLogic {
    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private MidnightLogic() { }

    static String day(long now) { return DAY.format(Instant.ofEpochMilli(now).atZone(ZoneId.systemDefault()).toLocalDate()); }

    static boolean crossed(long from, long to) { return !day(from).equals(day(to)); }
}
