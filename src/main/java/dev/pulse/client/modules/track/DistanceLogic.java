package dev.pulse.client.modules.track;

/** Accumulates session movement while excluding teleports and world changes. */
final class DistanceLogic {
    private double foot;
    private double air;
    private double swim;
    private double ride;

    void clear() { foot = 0; air = 0; swim = 0; ride = 0; }

    void add(int category, double blocks) {
        if (blocks <= 0) return;
        if (category == 0) foot += blocks;
        else if (category == 1) air += blocks;
        else if (category == 2) swim += blocks;
        else if (category == 3) ride += blocks;
    }

    double foot() { return foot; }
    double air() { return air; }
    double swim() { return swim; }
    double ride() { return ride; }
    double total() { return foot + air + swim + ride; }

    static boolean isTeleport(double dx, double dy, double dz) { return Math.sqrt(dx * dx + dy * dy + dz * dz) > 10; }
}
