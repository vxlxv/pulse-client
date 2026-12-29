package dev.pulse.client.modules.visual;

/** Eases the magnification independently of the frame rate. */
final class ZoomState {
    static final double MAX = 20;
    private static final double WHEEL_STEP = 1.2;

    private double current = 1;
    private double target = 1;

    void start(double factor) { target = factor; }

    void stop() { target = 1; }

    void reset() { current = target = 1; }

    void scroll(int direction) { target = Math.max(1.1, Math.min(MAX, target * (direction > 0 ? WHEEL_STEP : 1 / WHEEL_STEP))); }

    /** @param speed fraction of the remaining distance covered per second, as an exponent; 0 jumps at once */
    void update(double seconds, double speed) {
        current = speed <= 0 ? target : target + (current - target) * Math.exp(-speed * seconds);
        if (Math.abs(current - target) < 0.001) current = target;
    }

    double value() { return current; }
}
