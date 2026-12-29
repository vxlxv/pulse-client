package dev.pulse.client.service;

/** Single place every overlay asks before showing something identifying. Stream Mode installs the active policy. */
public final class Privacy {
    public interface Policy {
        String playerName(String name);
        String server(String address);
        /** Replaces known names and addresses inside free text. */
        String text(String text);
        boolean hideCoordinates();
        boolean hideNotifications();
        boolean hideMusic();
    }

    private static final Policy OPEN = new Policy() {
        @Override public String playerName(String name) { return name; }
        @Override public String server(String address) { return address; }
        @Override public String text(String text) { return text; }
        @Override public boolean hideCoordinates() { return false; }
        @Override public boolean hideNotifications() { return false; }
        @Override public boolean hideMusic() { return false; }
    };

    private static volatile Policy policy = OPEN;

    private Privacy() { }

    public static Policy get() { return policy; }

    /** Null restores the default, which hides nothing. */
    public static void install(Policy active) { policy = active == null ? OPEN : active; }
}
