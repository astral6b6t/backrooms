package dev.backrooms.layout;

public final class PoolPlan {
    private static final int PLAN_KEY = 1000;
    private static final double NARROW_CHANCE = 0.3;
    private static final double WALL_CHANCE = 0.9;
    private static final double DOOR_CHANCE = 0.8;
    private static final int DOOR_WIDTH = 4;
    private static final double PILLAR_CHANCE = 0.5;
    private static final int PILLAR_ROOM = 10;

    private final boolean[] walls = new boolean[RegionPlan.SIZE * RegionPlan.SIZE];

    public PoolPlan(long seed, int layer, int regionX, int regionZ) {
        int key = PLAN_KEY + layer;
        int[] cols = GridLines.split(seed, key, regionX, regionZ, 0, NARROW_CHANCE);
        int[] rows = GridLines.split(seed, key, regionX, regionZ, 1, NARROW_CHANCE);
        for (int j = 0; j < rows.length; j++) {
            for (int i = 0; i < cols.length; i++) {
                long id = Hash.mix(seed, key, regionX * 64L + i, regionZ * 64L + j, 91);
                this.placeCell(id, cols[i], rows[j], GridLines.end(cols, i) - cols[i], GridLines.end(rows, j) - rows[j]);
            }
        }
    }

    public boolean isWall(int localX, int localZ) {
        return this.walls[localZ * RegionPlan.SIZE + localX];
    }

    private void placeCell(long id, int x, int z, int width, int depth) {
        boolean north = roll(id, 1) < WALL_CHANCE;
        boolean west = roll(id, 2) < WALL_CHANCE;
        if (north) this.wall(x, z, width, true, roll(id, 3) < DOOR_CHANCE, roll(id, 5));
        if (west) this.wall(x, z, depth, false, roll(id, 4) < DOOR_CHANCE, roll(id, 6));
        if (north || west) this.set(x, z);
        if (width >= PILLAR_ROOM && depth >= PILLAR_ROOM && roll(id, 7) < PILLAR_CHANCE) this.pillar(x + width / 2, z + depth / 2);
    }

    private void wall(int x, int z, int length, boolean alongX, boolean door, double doorRoll) {
        int doorStart = 1 + (int) (doorRoll * Math.max(1, length - DOOR_WIDTH - 1));
        for (int a = 0; a <= length; a++) {
            if (door && a >= doorStart && a < doorStart + DOOR_WIDTH) continue;
            if (alongX) this.set(x + a, z);
            else this.set(x, z + a);
        }
    }

    private void pillar(int x, int z) {
        this.set(x, z);
        this.set(x - 1, z);
        this.set(x, z - 1);
        this.set(x - 1, z - 1);
    }

    private void set(int x, int z) {
        if (x >= 0 && x < RegionPlan.SIZE && z >= 0 && z < RegionPlan.SIZE) this.walls[z * RegionPlan.SIZE + x] = true;
    }

    private static double roll(long id, int salt) {
        return Hash.unit(id, salt, 0, 0, 92);
    }
}
