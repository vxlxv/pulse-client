package dev.pulse.client.modules.hud;

/** Min, max and mean of the most recent samples. */
final class RollingStats {
    private final double[] samples;
    private int size;
    private int next;

    RollingStats(int capacity) { samples = new double[capacity]; }

    void add(double value) {
        samples[next] = value;
        next = (next + 1) % samples.length;
        size = Math.min(size + 1, samples.length);
    }

    void clear() { size = next = 0; }

    int size() { return size; }

    /** Oldest first. */
    double get(int index) { return samples[(next - size + index + samples.length) % samples.length]; }

    double average() {
        double sum = 0;
        for (int i = 0; i < size; i++) sum += samples[i];
        return size == 0 ? 0 : sum / size;
    }

    /** The sample that only the given fraction of samples exceeds or equals, e.g. 0.01 for the slowest 1%. */
    double slowest(double fraction) {
        if (size == 0) return 0;
        double[] sorted = java.util.Arrays.copyOf(samples, size);
        java.util.Arrays.sort(sorted);
        return sorted[size - Math.max(1, (int) Math.ceil(size * fraction))];
    }

    double min() {
        double min = size == 0 ? 0 : samples[0];
        for (int i = 1; i < size; i++) min = Math.min(min, samples[i]);
        return min;
    }

    double max() {
        double max = 0;
        for (int i = 0; i < size; i++) max = Math.max(max, samples[i]);
        return max;
    }
}
