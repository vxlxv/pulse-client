package dev.pulse.client.modules.track;

/** Integer portal conversions, including the floor required for negative coordinates. */
final class PortalLogic {
    private PortalLogic() { }

    static int toNether(int coordinate) { return (int) Math.floor(coordinate / 8.0); }

    static int toOverworld(int coordinate) { return coordinate * 8; }

    static String format(int x, int z) { return x + ", " + z; }
}
