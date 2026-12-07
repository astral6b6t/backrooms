package dev.backrooms.layout;

public final class Pit {
    private static final double CHANCE = 0.04;
    private static final int MIN_SIZE = 8;
    private static final int MAX_SIZE = 16;
    private static final int QUADRANT = RegionPlan.SIZE / 2;
    private static final int ROOF_Y = Floors.floorY(Floors.BACKROOMS_HIGHEST) + Floors.PERIOD - 1;

    public final Box box;

    private Pit(Box box) {
        this.box = box;
    }

    public static Pit of(long seed, int regionX, int regionZ, Structures structures) {
        if (Hash.unit(seed, regionX, regionZ, 0, 61) >= CHANCE) return null;
        int size = Hash.range(seed, regionX, regionZ, 0, 62, MIN_SIZE, MAX_SIZE);
        int localX = Hash.range(seed, regionX, regionZ, 0, 63, 1, QUADRANT - 1 - size);
        int localZ = Hash.range(seed, regionX, regionZ, 0, 64, QUADRANT + 1, RegionPlan.SIZE - 1 - size);
        int minX = regionX * RegionPlan.SIZE + localX;
        int minZ = regionZ * RegionPlan.SIZE + localZ;
        Box box = new Box(minX, minZ, minX + size - 1, minZ + size - 1);
        return structures.isBlocked(box.grow(4)) ? null : new Pit(box);
    }

    public void write(Tile[] column) {
        for (int i = 0; i < ROOF_Y - Floors.MIN_Y; i++) column[i] = Tile.AIR;
    }
}
