package dev.pulse.client.modules.extra;

final class AirTimerLogic {
    private AirTimerLogic() { }

    static int remainingSeconds(int air, int maxAir) {
        if (air <= 0 || maxAir <= 0) return 0;
        return (int) Math.ceil(Math.max(0, Math.min(maxAir, air)) / 20.0);
    }

    static double fraction(int air, int maxAir) {
        if (maxAir <= 0) return 0;
        return Math.max(0, Math.min(1, air / (double) maxAir));
    }

    static boolean shouldHide(boolean underWater, int air, int maxAir, boolean waterBreathing) {
        return waterBreathing || (!underWater && air >= maxAir);
    }
}
