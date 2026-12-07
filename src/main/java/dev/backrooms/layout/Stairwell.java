package dev.backrooms.layout;

public final class Stairwell {
    public static final int STEPS = 6;
    private static final double CHANCE = 0.2;
    private static final int LENGTH = STEPS + 4;
    private static final int WIDTH = 4;
    private static final int QUADRANT = RegionPlan.SIZE / 2;

    public final int lowerFloor;
    private final boolean alongX;
    private final boolean positive;
    private final int minAlong;
    private final int minAcross;

    private Stairwell(int lowerFloor, boolean alongX, boolean positive, int minAlong, int minAcross) {
        this.lowerFloor = lowerFloor;
        this.alongX = alongX;
        this.positive = positive;
        this.minAlong = minAlong;
        this.minAcross = minAcross;
    }

    public static Stairwell of(long seed, int lowerFloor, int regionX, int regionZ, RiftLookup rifts) {
        if (!Floors.isBackrooms(lowerFloor) || lowerFloor >= Floors.BACKROOMS_HIGHEST) return null;
        if (Hash.unit(seed, lowerFloor, regionX, regionZ, 31) >= CHANCE) return null;
        boolean alongX = Hash.unit(seed, lowerFloor, regionX, regionZ, 32) < 0.5;
        boolean positive = Hash.unit(seed, lowerFloor, regionX, regionZ, 33) < 0.5;
        int quadrantStart = Math.floorMod(lowerFloor, 2) == 0 ? 1 : QUADRANT + 1;
        int quadrantEnd = quadrantStart + QUADRANT - 3;
        int localAlong = Hash.range(seed, lowerFloor, regionX, regionZ, 34, quadrantStart, quadrantEnd - LENGTH + 1);
        int localAcross = Hash.range(seed, lowerFloor, regionX, regionZ, 35, quadrantStart, quadrantEnd - WIDTH + 1);
        int originAlong = (alongX ? regionX : regionZ) * RegionPlan.SIZE;
        int originAcross = (alongX ? regionZ : regionX) * RegionPlan.SIZE;
        Stairwell stairwell = new Stairwell(lowerFloor, alongX, positive, originAlong + localAlong, originAcross + localAcross);
        return stairwell.touchesRift(rifts) ? null : stairwell;
    }

    public boolean covers(int x, int z) {
        int a = this.along(x, z);
        int c = this.across(x, z);
        return a >= 0 && a < LENGTH && c >= 0 && c < WIDTH;
    }

    public int stepIndex(int x, int z) {
        if (!this.covers(x, z)) return -1;
        int a = this.along(x, z);
        int c = this.across(x, z);
        if (c < 1 || c > 2 || a < 2 || a > STEPS + 1) return -1;
        return this.positive ? a - 2 : STEPS + 1 - a;
    }

    public Dir ascent() {
        return Dir.along(this.alongX, this.positive);
    }

    private boolean touchesRift(RiftLookup rifts) {
        int[][] corners = {{0, 0}, {LENGTH - 1, 0}, {0, WIDTH - 1}, {LENGTH - 1, WIDTH - 1}};
        for (int[] corner : corners) {
            int x = this.worldX(corner[0], corner[1]);
            int z = this.worldZ(corner[0], corner[1]);
            Rift rift = rifts.at(x, z);
            if (rift != null && rift.within(x, z)) return true;
        }
        return false;
    }

    private int worldX(int a, int c) {
        return this.alongX ? this.minAlong + a : this.minAcross + c;
    }

    private int worldZ(int a, int c) {
        return this.alongX ? this.minAcross + c : this.minAlong + a;
    }

    private int along(int x, int z) {
        return (this.alongX ? x : z) - this.minAlong;
    }

    private int across(int x, int z) {
        return (this.alongX ? z : x) - this.minAcross;
    }
}
