package dev.backrooms.layout;

public final class FlatExpanse {
    private static final int GRID = 2048;
    private static final int OFFSET = GRID / 2;
    private static final int MARGIN = 64;
    private static final double CHANCE = 0.5;
    private static final int MIN_SIZE = 900;
    private static final int MAX_SIZE = 1200;

    public final Box box;

    private FlatExpanse(Box box) {
        this.box = box;
    }

    public static int cellOf(int coordinate) {
        return Math.floorDiv(coordinate + OFFSET, GRID);
    }

    public static FlatExpanse of(long seed, int cellX, int cellZ) {
        if (Hash.unit(seed, cellX, cellZ, 0, 111) >= CHANCE) return null;
        int size = Hash.range(seed, cellX, cellZ, 0, 112, MIN_SIZE, MAX_SIZE);
        int minX = cellX * GRID - OFFSET + MARGIN + Hash.range(seed, cellX, cellZ, 0, 113, 0, GRID - 2 * MARGIN - size);
        int minZ = cellZ * GRID - OFFSET + MARGIN + Hash.range(seed, cellX, cellZ, 0, 114, 0, GRID - 2 * MARGIN - size);
        return new FlatExpanse(new Box(minX, minZ, minX + size - 1, minZ + size - 1));
    }
}
