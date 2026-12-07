package dev.backrooms.layout;

public final class PoolHall {
    private static final int GRID = 1024;
    private static final int OFFSET = GRID / 2;
    private static final int MARGIN = 40;
    private static final double CHANCE = 0.5;
    private static final int MIN_SIZE = 160;
    private static final int MAX_SIZE = 240;
    private static final int CELL = 12;
    private static final int PILLAR = 2;
    private static final double POOL_CHANCE = 0.45;
    private static final double PARTITION_CHANCE = 0.2;
    private static final int ARCH_HEIGHT = 9;
    private static final int OPENING_PERIOD = 40;
    private static final int OPENING_WIDTH = 4;
    private static final int LIGHT_PERIOD = 6;
    private static final int LIGHT_ON = 4;
    private static final int FLOOR_Y = Floors.floorY(Floors.BACKROOMS_LOWEST);
    private static final int ROOF_Y = Floors.floorY(Floors.BACKROOMS_HIGHEST) + Floors.PERIOD - 1;
    private static final int BASIN_Y = FLOOR_Y - 4;

    public final Box box;
    private final long seed;

    private PoolHall(long seed, Box box) {
        this.seed = seed;
        this.box = box;
    }

    public static int cellOf(int coordinate) {
        return Math.floorDiv(coordinate + OFFSET, GRID);
    }

    public static PoolHall of(long seed, int cellX, int cellZ, Structures structures) {
        if (Hash.unit(seed, cellX, cellZ, 0, 71) >= CHANCE) return null;
        int size = Hash.range(seed, cellX, cellZ, 0, 72, MIN_SIZE, MAX_SIZE);
        int minX = cellX * GRID - OFFSET + MARGIN + Hash.range(seed, cellX, cellZ, 0, 73, 0, GRID - 2 * MARGIN - size);
        int minZ = cellZ * GRID - OFFSET + MARGIN + Hash.range(seed, cellX, cellZ, 0, 74, 0, GRID - 2 * MARGIN - size);
        Box box = new Box(minX, minZ, minX + size - 1, minZ + size - 1);
        if (box.grow(16).intersects(Box.ARRIVAL) || structures.riftIntersects(box.grow(8))) return null;
        return new PoolHall(seed, box);
    }

    public void write(Tile[] column, int x, int z) {
        int lx = x - this.box.minX();
        int lz = z - this.box.minZ();
        fill(column, BASIN_Y, FLOOR_Y, Tile.POOL_TILE);
        fill(column, FLOOR_Y + 1, ROOF_Y - 1, Tile.AIR);
        column[ROOF_Y - Floors.MIN_Y] = isLight(lx, lz) ? Tile.POOL_LIGHT : Tile.POOL_TILE;
        if (this.isPerimeter(lx, lz)) {
            this.writePerimeter(column, lx, lz);
            return;
        }
        if (Math.floorMod(lx, CELL) < PILLAR && Math.floorMod(lz, CELL) < PILLAR) {
            fill(column, FLOOR_Y + 1, ROOF_Y - 1, Tile.POOL_TILE);
            return;
        }
        if (this.isPartition(lx, lz)) {
            fill(column, FLOOR_Y + 1 + ARCH_HEIGHT, ROOF_Y - 1, Tile.POOL_TILE);
            if (!this.isArch(lx, lz)) fill(column, FLOOR_Y + 1, FLOOR_Y + ARCH_HEIGHT, Tile.POOL_TILE);
            return;
        }
        this.writeWater(column, lx, lz);
    }

    private void writeWater(Tile[] column, int lx, int lz) {
        int ix = Math.floorMod(lx, CELL);
        int iz = Math.floorMod(lz, CELL);
        if (ix < PILLAR || iz < PILLAR || ix > CELL - 2 || iz > CELL - 2) return;
        int cellX = Math.floorDiv(lx, CELL);
        int cellZ = Math.floorDiv(lz, CELL);
        if (!this.isInside(cellX, cellZ) || Hash.unit(this.seed, cellX, cellZ, this.box.minX(), 75) >= POOL_CHANCE) return;
        int depth = Hash.range(this.seed, cellX, cellZ, this.box.minZ(), 76, 1, 3);
        fill(column, FLOOR_Y - depth + 1, FLOOR_Y, Tile.WATER);
    }

    private boolean isInside(int cellX, int cellZ) {
        return (cellX + 1) * CELL <= this.box.width() - 1 && (cellZ + 1) * CELL <= this.box.depth() - 1;
    }

    private boolean isPerimeter(int lx, int lz) {
        return lx == 0 || lz == 0 || lx == this.box.width() - 1 || lz == this.box.depth() - 1;
    }

    private void writePerimeter(Tile[] column, int lx, int lz) {
        fill(column, FLOOR_Y + 1, ROOF_Y - 1, Tile.POOL_TILE);
        int along = lx == 0 || lx == this.box.width() - 1 ? lz : lx;
        int phase = Math.floorMod(along, OPENING_PERIOD);
        for (int floor = Floors.BACKROOMS_LOWEST; floor <= Floors.BACKROOMS_HIGHEST; floor++) {
            int start = 6 + 12 * (floor - Floors.BACKROOMS_LOWEST);
            if (phase < start || phase >= start + OPENING_WIDTH) continue;
            int floorY = Floors.floorY(floor);
            fill(column, floorY + 1, floorY + 4, Tile.AIR);
        }
    }

    private boolean isPartition(int lx, int lz) {
        boolean westLine = Math.floorMod(lx, CELL) == 0;
        boolean northLine = Math.floorMod(lz, CELL) == 0;
        if (westLine && Hash.unit(this.seed, Math.floorDiv(lx, CELL), Math.floorDiv(lz, CELL), 1, 77) < PARTITION_CHANCE) return true;
        return northLine && Hash.unit(this.seed, Math.floorDiv(lx, CELL), Math.floorDiv(lz, CELL), 2, 77) < PARTITION_CHANCE;
    }

    private boolean isArch(int lx, int lz) {
        int along = Math.floorMod(lx, CELL) == 0 ? Math.floorMod(lz, CELL) : Math.floorMod(lx, CELL);
        return along >= 4 && along < 8;
    }

    private static boolean isLight(int lx, int lz) {
        return Math.floorMod(lz, LIGHT_PERIOD) == 3 && Math.floorMod(lx, LIGHT_PERIOD) < LIGHT_ON;
    }

    private static void fill(Tile[] column, int fromY, int toY, Tile tile) {
        for (int y = fromY; y <= toY; y++) column[y - Floors.MIN_Y] = tile;
    }
}
