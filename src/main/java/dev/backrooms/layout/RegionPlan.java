package dev.backrooms.layout;

public final class RegionPlan {
    public static final int SIZE = 48;
    private static final double WALL_CHANCE = 0.55;
    private static final double DOOR_CHANCE = 0.55;
    private static final double THIN_CHANCE = 0.35;
    private static final double CORRIDOR_THIN_CHANCE = 0.6;
    private static final double POST_CHANCE = 0.2;
    private static final int PILLAR_SPACING = 4;

    public final Zone zone;
    private final boolean[] walls = new boolean[SIZE * SIZE];

    public RegionPlan(long seed, int floor, int regionX, int regionZ) {
        this.zone = Zone.of(seed, floor, regionX, regionZ);
        if (this.zone == Zone.HALL) this.placePillars();
        else this.placeCells(seed, floor, regionX, regionZ);
    }

    public boolean isWall(int localX, int localZ) {
        return this.walls[localZ * SIZE + localX];
    }

    private void placePillars() {
        for (int z = 0; z < SIZE; z += PILLAR_SPACING) {
            for (int x = 0; x < SIZE; x += PILLAR_SPACING) this.set(x, z);
        }
    }

    private void placeCells(long seed, int floor, int regionX, int regionZ) {
        boolean eastWest = Hash.unit(seed, floor, regionX, regionZ, 11) < 0.5;
        boolean corridor = this.zone == Zone.CORRIDOR;
        int[] cols = GridLines.split(seed, floor, regionX, regionZ, 0, corridor && !eastWest ? CORRIDOR_THIN_CHANCE : THIN_CHANCE);
        int[] rows = GridLines.split(seed, floor, regionX, regionZ, 1, corridor && eastWest ? CORRIDOR_THIN_CHANCE : THIN_CHANCE);
        for (int j = 0; j < rows.length; j++) {
            for (int i = 0; i < cols.length; i++) {
                Cell cell = new Cell(cols[i], rows[j], GridLines.end(cols, i) - cols[i], GridLines.end(rows, j) - rows[j]);
                long id = Hash.mix(seed, floor, regionX * 64L + i, regionZ * 64L + j, 13);
                this.placeCell(cell, id, corridor, eastWest);
            }
        }
    }

    private void placeCell(Cell cell, long id, boolean corridor, boolean eastWest) {
        double northChance = corridor ? (eastWest ? 1.0 : 0.08) : WALL_CHANCE;
        double westChance = corridor ? (eastWest ? 0.08 : 1.0) : WALL_CHANCE;
        double northDoor = corridor && eastWest ? 0.1 : DOOR_CHANCE;
        double westDoor = corridor && !eastWest ? 0.1 : DOOR_CHANCE;
        boolean north = roll(id, 1) < northChance;
        boolean west = roll(id, 2) < westChance;
        if (north) this.wallAlongX(cell.x, cell.z, cell.width, roll(id, 3) < northDoor, roll(id, 5));
        if (west) this.wallAlongZ(cell.x, cell.z, cell.depth, roll(id, 4) < westDoor, roll(id, 6));
        if (north || west || roll(id, 8) < POST_CHANCE) this.set(cell.x, cell.z);
    }

    private void wallAlongX(int x, int z, int length, boolean door, double doorRoll) {
        int doorWidth = length >= 5 ? 2 : 1;
        int doorStart = 1 + (int) (doorRoll * Math.max(1, length - doorWidth - 1));
        for (int a = 0; a <= length; a++) {
            if (door && a >= doorStart && a < doorStart + doorWidth) continue;
            this.set(x + a, z);
        }
    }

    private void wallAlongZ(int x, int z, int length, boolean door, double doorRoll) {
        int doorWidth = length >= 5 ? 2 : 1;
        int doorStart = 1 + (int) (doorRoll * Math.max(1, length - doorWidth - 1));
        for (int a = 0; a <= length; a++) {
            if (door && a >= doorStart && a < doorStart + doorWidth) continue;
            this.set(x, z + a);
        }
    }

    private void set(int x, int z) {
        if (x >= 0 && x < SIZE && z >= 0 && z < SIZE) this.walls[z * SIZE + x] = true;
    }

    private static double roll(long id, int salt) {
        return Hash.unit(id, salt, 0, 0, 17);
    }

    private record Cell(int x, int z, int width, int depth) {
    }
}
