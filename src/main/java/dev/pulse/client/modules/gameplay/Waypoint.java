package dev.pulse.client.modules.gameplay;

final class Waypoint {
    String name;
    /** Server address or singleplayer world this belongs to. */
    final String place;
    final int dimension;
    int x;
    int y;
    int z;
    int color;
    boolean visible = true;

    Waypoint(String name, String place, int dimension, int x, int y, int z, int color) {
        this.name = name;
        this.place = place;
        this.dimension = dimension;
        this.x = x;
        this.y = y;
        this.z = z;
        this.color = color;
    }
}
