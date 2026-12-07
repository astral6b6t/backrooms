package dev.backrooms.layout;

public enum Dir {
    NORTH(0, -1),
    SOUTH(0, 1),
    WEST(-1, 0),
    EAST(1, 0);

    public final int dx;
    public final int dz;

    Dir(int dx, int dz) {
        this.dx = dx;
        this.dz = dz;
    }

    public Dir opposite() {
        return switch (this) {
            case NORTH -> SOUTH;
            case SOUTH -> NORTH;
            case WEST -> EAST;
            case EAST -> WEST;
        };
    }

    public static Dir along(boolean alongX, boolean positive) {
        if (alongX) return positive ? EAST : WEST;
        return positive ? SOUTH : NORTH;
    }
}
