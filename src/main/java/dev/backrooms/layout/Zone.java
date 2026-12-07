package dev.backrooms.layout;

public enum Zone {
    MAZE(0.9),
    CORRIDOR(0.9),
    HALL(0.8),
    DARK(0.12);

    private static final double HALL_SHARE = 0.15;
    private static final double CORRIDOR_SHARE = 0.25;
    private static final double DARK_SHARE = 0.12;

    public final double lightChance;

    Zone(double lightChance) {
        this.lightChance = lightChance;
    }

    public static Zone of(long seed, int floor, int regionX, int regionZ) {
        double roll = Hash.unit(seed, floor, regionX, regionZ, 7);
        if (roll < HALL_SHARE) return HALL;
        if (roll < HALL_SHARE + CORRIDOR_SHARE) return CORRIDOR;
        if (roll < HALL_SHARE + CORRIDOR_SHARE + DARK_SHARE) return DARK;
        return MAZE;
    }
}
