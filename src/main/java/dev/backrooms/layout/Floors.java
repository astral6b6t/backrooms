package dev.backrooms.layout;

public final class Floors {
    public static final int MIN_Y = -64;
    public static final int MAX_Y = 319;
    public static final int HEIGHT = MAX_Y - MIN_Y + 1;
    public static final int PERIOD = 6;
    public static final int BASE = 48;
    public static final int LOWEST = -18;
    public static final int HIGHEST = 44;
    public static final int BACKROOMS_LOWEST = 0;
    public static final int BACKROOMS_HIGHEST = 2;
    public static final int ARRIVAL = 0;
    public static final int ARRIVAL_X = 100;
    public static final int ARRIVAL_Z = 0;
    public static final int ARRIVAL_RADIUS = 12;

    private Floors() {
    }

    public static int floorY(int floor) {
        return BASE + PERIOD * floor;
    }

    public static int floorAt(int y) {
        return Math.floorDiv(y - BASE, PERIOD);
    }

    public static boolean isBackrooms(int floor) {
        return floor >= BACKROOMS_LOWEST && floor <= BACKROOMS_HIGHEST;
    }

    public static boolean isArrivalRoom(int floor, int x, int z) {
        return floor == ARRIVAL && Math.abs(x - ARRIVAL_X) <= ARRIVAL_RADIUS && Math.abs(z - ARRIVAL_Z) <= ARRIVAL_RADIUS;
    }
}
