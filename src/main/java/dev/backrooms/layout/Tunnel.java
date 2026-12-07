package dev.backrooms.layout;

public final class Tunnel {
    public static final int DESCENT = 88;
    private static final double CHANCE = 0.35;
    private static final int MIN_LENGTH = 2000;
    private static final int MAX_LENGTH = 4000;
    private static final int HALF_WIDTH = 1;
    private static final int WALL_OFFSET = HALF_WIDTH + 1;
    private static final int ENTRY = 2;
    private static final int OPENING = 5;
    private static final int LIGHT_SPACING = 8;
    private static final int TOP_Y = Floors.floorY(Floors.ARRIVAL);
    private static final int BOTTOM_Y = TOP_Y - DESCENT;

    public final int entranceX;
    public final int entranceZ;
    public final Dir dir;
    public final int length;
    private final long seed;

    private Tunnel(long seed, int entranceX, int entranceZ, Dir dir, int length) {
        this.seed = seed;
        this.entranceX = entranceX;
        this.entranceZ = entranceZ;
        this.dir = dir;
        this.length = length;
    }

    public static Tunnel of(long seed, int superX, int superZ, Structures structures) {
        if (Hash.unit(seed, superX, superZ, 0, 81) >= CHANCE) return null;
        int regionX = Math.floorDiv(superX * Rift.SUPER + Hash.range(seed, superX, superZ, 0, 82, 100, Rift.SUPER - 100), RegionPlan.SIZE);
        int regionZ = Math.floorDiv(superZ * Rift.SUPER + Hash.range(seed, superX, superZ, 0, 83, 100, Rift.SUPER - 100), RegionPlan.SIZE);
        int x = regionX * RegionPlan.SIZE + Hash.range(seed, superX, superZ, 0, 84, 31, 40);
        int z = regionZ * RegionPlan.SIZE + Hash.range(seed, superX, superZ, 0, 85, 7, 16);
        Dir dir = Dir.values()[Hash.range(seed, superX, superZ, 0, 86, 0, Dir.values().length - 1)];
        int length = Hash.range(seed, superX, superZ, 0, 87, MIN_LENGTH, MAX_LENGTH);
        Tunnel tunnel = new Tunnel(seed, x, z, dir, length);
        Box stairs = tunnel.boxUpTo(DESCENT + 1);
        return structures.isBlocked(stairs.grow(4)) || structures.pitIntersects(stairs) ? null : tunnel;
    }

    public boolean mayCover(int x, int z) {
        int t = this.along(x, z);
        return Math.abs(this.lateral(x, z)) <= WALL_OFFSET && t >= -ENTRY && t <= this.length;
    }

    public void write(Tile[] column, int x, int z) {
        int t = this.along(x, z);
        int l = this.lateral(x, z);
        if (t <= OPENING) clear(column, TOP_Y + 1, TOP_Y + 4);
        if (t <= 0) return;
        if (t <= DESCENT) this.writeStairs(column, t, l);
        else this.writeTunnel(column, t, l);
    }

    private void writeStairs(Tile[] column, int t, int l) {
        int stepY = TOP_Y - t;
        if (Math.abs(l) == WALL_OFFSET) {
            for (int y = stepY + 1; y <= Math.min(stepY + 4, TOP_Y - 1); y++) wall(column, y);
            return;
        }
        set(column, stepY, Tile.directed(Tile.Kind.STAIR, this.dir.opposite()));
        clear(column, stepY + 1, stepY + 4);
        if (stepY + 5 < TOP_Y) set(column, stepY + 5, this.isLit(t, l) ? Tile.LIGHT : Tile.CEILING);
    }

    private void writeTunnel(Tile[] column, int t, int l) {
        set(column, BOTTOM_Y, Tile.FLOOR);
        set(column, BOTTOM_Y + 5, this.isLit(t, l) ? Tile.LIGHT : Tile.CEILING);
        if (Math.abs(l) == WALL_OFFSET || t == this.length) {
            for (int y = BOTTOM_Y + 1; y <= BOTTOM_Y + 4; y++) wall(column, y);
            return;
        }
        clear(column, BOTTOM_Y + 1, BOTTOM_Y + 4);
    }

    private boolean isLit(int t, int l) {
        if (l != 0 || Math.floorMod(t, LIGHT_SPACING) != 0) return false;
        if (Darkness.isDark(this.seed, this.entranceX + this.dir.dx * t, this.entranceZ + this.dir.dz * t)) return false;
        double chance = Math.max(0.03, 0.9 * (1.0 - (double) t / this.length));
        return Hash.unit(this.seed, this.entranceX, this.entranceZ, t, 88) < chance;
    }

    private Box boxUpTo(int t) {
        int x1 = this.entranceX - this.dir.dx * ENTRY - Math.abs(this.dir.dz) * WALL_OFFSET;
        int z1 = this.entranceZ - this.dir.dz * ENTRY - Math.abs(this.dir.dx) * WALL_OFFSET;
        int x2 = this.entranceX + this.dir.dx * t + Math.abs(this.dir.dz) * WALL_OFFSET;
        int z2 = this.entranceZ + this.dir.dz * t + Math.abs(this.dir.dx) * WALL_OFFSET;
        return Box.spanning(x1, z1, x2, z2);
    }

    private int along(int x, int z) {
        return (x - this.entranceX) * this.dir.dx + (z - this.entranceZ) * this.dir.dz;
    }

    private int lateral(int x, int z) {
        return (z - this.entranceZ) * this.dir.dx - (x - this.entranceX) * this.dir.dz;
    }

    private static void set(Tile[] column, int y, Tile tile) {
        column[y - Floors.MIN_Y] = tile;
    }

    private static void wall(Tile[] column, int y) {
        if (!column[y - Floors.MIN_Y].isAir()) set(column, y, Tile.WALL);
    }

    private static void clear(Tile[] column, int fromY, int toY) {
        for (int y = fromY; y <= toY; y++) set(column, y, Tile.AIR);
    }
}
