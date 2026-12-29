package dev.pulse.client.modules.visual;

/** Lets a given percentage of calls through, spread evenly. */
final class DensityGate {
    private int accumulated;

    boolean pass(int percent) {
        accumulated += percent;
        if (accumulated < 100) return false;
        accumulated -= 100;
        return true;
    }
}
