package dev.backrooms.layout;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public final class PoolHall {
    private static final int GRID = 1024;
    private static final int OFFSET = GRID / 2;
    private static final int MARGIN = 40;
    private static final double CHANCE = 0.5;
    private static final int MIN_SIZE = 160;
    private static final int MAX_SIZE = 240;
    private static final int CANAL_DEPTH = 2;
    private static final int OPENING_PERIOD = 40;
    private static final int OPENING_WIDTH = 4;
    private static final int LIGHT_PERIOD = 6;
    private static final int LIGHT_ON = 4;
    private static final double HOLE_CHANCE = 0.35;
    private static final int HOLE_MIN = 8;
    private static final int HOLE_MAX = 16;
    private static final int LOWER = 0;
    private static final int UPPER = 1;
    private static final int LOWER_FLOOR_Y = Floors.floorY(Floors.BACKROOMS_LOWEST);
    private static final int UPPER_FLOOR_Y = Floors.floorY(Floors.BACKROOMS_HIGHEST);
    private static final int SLAB_Y = UPPER_FLOOR_Y - CANAL_DEPTH;
    private static final int ROOF_Y = UPPER_FLOOR_Y + Floors.PERIOD - 1;
    private static final int BASIN_Y = LOWER_FLOOR_Y - 4;

    public final Box box;
    private final long seed;
    private final Map<Long, PoolPlan> plans = new HashMap<>();
    private final Map<Long, Optional<Box>> holes = new HashMap<>();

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
        boolean dark = Darkness.isDark(this.seed, x, z);
        boolean lit = isLight(x, z) && !dark;
        fill(column, BASIN_Y, LOWER_FLOOR_Y, Tile.POOL_TILE);
        fill(column, LOWER_FLOOR_Y + 1, SLAB_Y - 1, Tile.AIR);
        fill(column, SLAB_Y, UPPER_FLOOR_Y, Tile.POOL_TILE);
        fill(column, UPPER_FLOOR_Y + 1, ROOF_Y - 1, Tile.AIR);
        column[ROOF_Y - Floors.MIN_Y] = lit ? Tile.POOL_LIGHT : Tile.POOL_TILE;
        if (this.isPerimeter(x, z)) {
            this.writePerimeter(column, x, z);
            return;
        }
        this.writeLayer(column, LOWER, LOWER_FLOOR_Y, SLAB_Y - 1, x, z);
        if (this.isHole(x, z)) {
            fill(column, SLAB_Y, ROOF_Y - 1, Tile.AIR);
            return;
        }
        if (lit && !this.isWall(LOWER, x, z)) column[SLAB_Y - Floors.MIN_Y] = Tile.POOL_LIGHT;
        this.writeLayer(column, UPPER, UPPER_FLOOR_Y, ROOF_Y - 1, x, z);
    }

    private void writeLayer(Tile[] column, int layer, int floorY, int topY, int x, int z) {
        if (this.isWall(layer, x, z)) fill(column, floorY + 1, topY, Tile.POOL_TILE);
        else if (this.isCanal(layer, x, z)) fill(column, floorY - CANAL_DEPTH + 1, floorY, Tile.WATER);
    }

    private boolean isCanal(int layer, int x, int z) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (this.isWall(layer, x + dx, z + dz)) return false;
                if (layer == UPPER && this.isHole(x + dx, z + dz)) return false;
            }
        }
        return true;
    }

    private boolean isWall(int layer, int x, int z) {
        if (!this.box.contains(x, z) || this.isPerimeter(x, z)) return true;
        int regionX = Math.floorDiv(x, RegionPlan.SIZE);
        int regionZ = Math.floorDiv(z, RegionPlan.SIZE);
        PoolPlan plan = this.plans.computeIfAbsent(Keys.of(layer, regionX, regionZ), key -> new PoolPlan(this.seed, layer, regionX, regionZ));
        return plan.isWall(Math.floorMod(x, RegionPlan.SIZE), Math.floorMod(z, RegionPlan.SIZE));
    }

    private boolean isHole(int x, int z) {
        int regionX = Math.floorDiv(x, RegionPlan.SIZE);
        int regionZ = Math.floorDiv(z, RegionPlan.SIZE);
        Box hole = this.holes.computeIfAbsent(Keys.of(0, regionX, regionZ), key -> Optional.ofNullable(this.hole(regionX, regionZ))).orElse(null);
        return hole != null && hole.contains(x, z);
    }

    private Box hole(int regionX, int regionZ) {
        if (Hash.unit(this.seed, regionX, regionZ, 0, 97) >= HOLE_CHANCE) return null;
        int size = Hash.range(this.seed, regionX, regionZ, 0, 98, HOLE_MIN, HOLE_MAX);
        int minX = regionX * RegionPlan.SIZE + Hash.range(this.seed, regionX, regionZ, 0, 99, 2, RegionPlan.SIZE - 2 - size);
        int minZ = regionZ * RegionPlan.SIZE + Hash.range(this.seed, regionX, regionZ, 0, 100, 2, RegionPlan.SIZE - 2 - size);
        Box hole = new Box(minX, minZ, minX + size - 1, minZ + size - 1);
        Box inner = this.box.grow(-4);
        return inner.contains(hole.minX(), hole.minZ()) && inner.contains(hole.maxX(), hole.maxZ()) ? hole : null;
    }

    private boolean isPerimeter(int x, int z) {
        return x == this.box.minX() || z == this.box.minZ() || x == this.box.maxX() || z == this.box.maxZ();
    }

    private void writePerimeter(Tile[] column, int x, int z) {
        fill(column, LOWER_FLOOR_Y + 1, ROOF_Y - 1, Tile.POOL_TILE);
        int along = x == this.box.minX() || x == this.box.maxX() ? z - this.box.minZ() : x - this.box.minX();
        int phase = Math.floorMod(along, OPENING_PERIOD);
        for (int floor = Floors.BACKROOMS_LOWEST; floor <= Floors.BACKROOMS_HIGHEST; floor++) {
            int start = 6 + 12 * (floor - Floors.BACKROOMS_LOWEST);
            if (phase < start || phase >= start + OPENING_WIDTH) continue;
            int floorY = Floors.floorY(floor);
            fill(column, floorY + 1, floorY + 4, Tile.AIR);
        }
    }

    private static boolean isLight(int x, int z) {
        return Math.floorMod(z, LIGHT_PERIOD) == 3 && Math.floorMod(x, LIGHT_PERIOD) < LIGHT_ON;
    }

    private static void fill(Tile[] column, int fromY, int toY, Tile tile) {
        for (int y = fromY; y <= toY; y++) column[y - Floors.MIN_Y] = tile;
    }
}
