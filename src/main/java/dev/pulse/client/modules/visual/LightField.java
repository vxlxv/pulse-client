package dev.pulse.client.modules.visual;

/** An immutable set of moving light sources. Chunk builder threads read it while the game thread prepares the next one. */
final class LightField {
    static final LightField EMPTY = new LightField(new Source[0], 1);

    static final class Source {
        final double x;
        final double y;
        final double z;
        final int level;

        Source(double x, double y, double z, int level) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.level = level;
        }

        boolean isNear(Source other, double tolerance) {
            return level == other.level && Math.abs(x - other.x) < tolerance && Math.abs(y - other.y) < tolerance && Math.abs(z - other.z) < tolerance;
        }
    }

    final Source[] sources;
    private final double radius;

    LightField(Source[] sources, double radius) {
        this.sources = sources;
        this.radius = radius;
    }

    /** Light level from 0 to 15 at a block, fading linearly to nothing at the radius. */
    double levelAt(int blockX, int blockY, int blockZ) {
        double brightest = 0;
        for (Source source : sources) {
            double dx = blockX + 0.5 - source.x;
            double dy = blockY + 0.5 - source.y;
            double dz = blockZ + 0.5 - source.z;
            double squared = dx * dx + dy * dy + dz * dz;
            if (squared < radius * radius) brightest = Math.max(brightest, source.level * (1 - Math.sqrt(squared) / radius));
        }
        return brightest;
    }

    /** Raises the block light in Minecraft's packed format, where every level spans 16 steps. Sky light is kept. */
    int raise(int packed, int blockX, int blockY, int blockZ) {
        int light = (int) (levelAt(blockX, blockY, blockZ) * 16);
        return light > (packed & 0xFFFF) ? packed & 0xFFFF0000 | light : packed;
    }
}
