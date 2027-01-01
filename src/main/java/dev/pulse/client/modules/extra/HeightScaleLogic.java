package dev.pulse.client.modules.extra;

final class HeightScaleLogic {
    private HeightScaleLogic() { }

    static double fraction(double height, double lowest, double highest) {
        double span = highest - lowest;
        if (span <= 0) return 0;
        return Math.max(0, Math.min(1, (height - lowest) / span));
    }
}
