package dev.backrooms.layout;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public final class ColumnBuilder {
    private static final int STRIPE_SPACING = 8;
    private static final int STRIPE_OFFSET = 4;
    private static final int SEGMENT = 6;
    private static final int SEGMENT_LIT = 4;

    private final long seed;
    private final Structures structures;
    private final Map<Long, RegionPlan> plans = new HashMap<>();
    private final Map<Long, Optional<Stairwell>> stairwells = new HashMap<>();

    public ColumnBuilder(long seed) {
        this.seed = seed;
        this.structures = new Structures(seed);
    }

    public Tile[] build(int x, int z) {
        Tile[] column = new Tile[Floors.HEIGHT];
        Arrays.fill(column, Tile.FILLER);
        column[0] = Tile.BEDROCK;
        column[Floors.HEIGHT - 1] = Tile.BEDROCK;
        Rift rift = this.structures.riftAt(x, z);
        for (int floor = Floors.LOWEST; floor <= Floors.HIGHEST; floor++) this.writeFloor(column, floor, x, z, rift);
        this.openRiftEnds(column, x, z, rift);
        this.writeStructures(column, x, z);
        for (int floor = Floors.BACKROOMS_LOWEST; floor < Floors.BACKROOMS_HIGHEST; floor++) this.writeStairs(column, floor, x, z);
        if (rift != null && rift.within(x, z)) this.writeServiceStairs(column, x, z, rift);
        for (Tunnel tunnel : this.structures.tunnelsAt(x, z)) tunnel.write(column, x, z);
        return column;
    }

    public Zone zoneAt(int floor, int x, int z) {
        return this.plan(floor, Math.floorDiv(x, RegionPlan.SIZE), Math.floorDiv(z, RegionPlan.SIZE)).zone;
    }

    private void writeStructures(Tile[] column, int x, int z) {
        PoolHall pool = this.structures.poolAt(x, z);
        if (pool != null) pool.write(column, x, z);
        Pit pit = this.structures.pitAt(x, z);
        if (pit != null) pit.write(column);
    }

    private void writeFloor(Tile[] column, int floor, int x, int z, Rift rift) {
        Rift.Part part = rift == null ? Rift.Part.NONE : rift.part(floor, x, z);
        int floorY = Floors.floorY(floor);
        switch (part) {
            case GAP -> this.writeGap(column, floorY, rift.isBridge(floor, x, z));
            case ROOM -> RiftRoom.write(column, floorY, rift.roomDepth(x, z), rift.roomOffset(x, z), rift.awayFromGap(x, z), Darkness.isDark(this.seed, x, z));
            case SERVICE -> this.writeBackrooms(column, floor, x, z, true);
            case NONE -> {
                if (Floors.isBackrooms(floor)) this.writeBackrooms(column, floor, x, z, this.isCleared(floor, x, z));
            }
        }
    }

    private void writeGap(Tile[] column, int floorY, boolean bridge) {
        int base = floorY - Floors.MIN_Y;
        for (int i = 0; i < Floors.PERIOD; i++) column[base + i] = Tile.AIR;
        if (bridge) column[base] = Tile.BRIDGE;
    }

    private void writeBackrooms(Tile[] column, int floor, int x, int z, boolean cleared) {
        int regionX = Math.floorDiv(x, RegionPlan.SIZE);
        int regionZ = Math.floorDiv(z, RegionPlan.SIZE);
        RegionPlan plan = this.plan(floor, regionX, regionZ);
        boolean wall = !cleared && plan.isWall(Math.floorMod(x, RegionPlan.SIZE), Math.floorMod(z, RegionPlan.SIZE));
        int base = Floors.floorY(floor) - Floors.MIN_Y;
        column[base] = Tile.FLOOR;
        if (wall) {
            for (int i = 1; i <= 4; i++) column[base + i] = Tile.WALL;
            column[base + 5] = Tile.CEILING;
            return;
        }
        for (int i = 1; i <= 4; i++) column[base + i] = Tile.AIR;
        column[base + 5] = this.isLit(floor, x, z, regionX, regionZ, plan.zone) ? Tile.LIGHT : Tile.CEILING;
    }

    private boolean isLit(int floor, int x, int z, int regionX, int regionZ, Zone zone) {
        boolean alongX = Hash.unit(this.seed, floor, regionX, regionZ, 41) < 0.5;
        int along = alongX ? x : z;
        int across = alongX ? z : x;
        if (Math.floorMod(across, STRIPE_SPACING) != STRIPE_OFFSET || Math.floorMod(along, SEGMENT) >= SEGMENT_LIT) return false;
        if (Floors.isArrivalRoom(floor, x, z)) return true;
        if (Darkness.isDark(this.seed, x, z)) return false;
        return Hash.unit(this.seed, floor, across, Math.floorDiv(along, SEGMENT), 9) < zone.lightChance;
    }

    private boolean isCleared(int floor, int x, int z) {
        if (Floors.isArrivalRoom(floor, x, z)) return true;
        if (floor == Floors.BACKROOMS_LOWEST && this.structures.isFlat(x, z)) return true;
        return this.coversStairs(floor, x, z) || this.coversStairs(floor - 1, x, z);
    }

    private boolean coversStairs(int lowerFloor, int x, int z) {
        Stairwell stairwell = this.stairwell(lowerFloor, Math.floorDiv(x, RegionPlan.SIZE), Math.floorDiv(z, RegionPlan.SIZE));
        return stairwell != null && stairwell.covers(x, z);
    }

    private void writeStairs(Tile[] column, int lowerFloor, int x, int z) {
        Stairwell stairwell = this.stairwell(lowerFloor, Math.floorDiv(x, RegionPlan.SIZE), Math.floorDiv(z, RegionPlan.SIZE));
        if (stairwell == null) return;
        int step = stairwell.stepIndex(x, z);
        if (step >= 0) placeStep(column, lowerFloor, step, stairwell.ascent());
    }

    private void writeServiceStairs(Tile[] column, int x, int z, Rift rift) {
        for (int floor = Floors.LOWEST; floor < Floors.HIGHEST; floor++) {
            int step = rift.serviceStep(floor, x, z);
            if (step >= 0 && rift.part(floor + 1, x, z) == Rift.Part.SERVICE) placeStep(column, floor, step, rift.serviceAscent());
        }
    }

    private static void placeStep(Tile[] column, int lowerFloor, int step, Dir ascent) {
        int base = Floors.floorY(lowerFloor) - Floors.MIN_Y;
        int stepIndex = base + 1 + step;
        for (int i = base + 1; i < stepIndex; i++) column[i] = Tile.FILLER;
        column[stepIndex] = Tile.directed(Tile.Kind.STAIR, ascent);
        for (int i = stepIndex + 1; i <= stepIndex + 4; i++) column[i] = Tile.AIR;
    }

    private void openRiftEnds(Tile[] column, int x, int z, Rift rift) {
        if (rift == null) return;
        if (rift.part(Floors.LOWEST, x, z) == Rift.Part.GAP) {
            for (int i = 0; i < Floors.floorY(Floors.LOWEST) - Floors.MIN_Y; i++) column[i] = Tile.AIR;
        }
        if (rift.part(Floors.HIGHEST, x, z) == Rift.Part.GAP) {
            for (int i = Floors.floorY(Floors.HIGHEST) + Floors.PERIOD - Floors.MIN_Y; i < Floors.HEIGHT; i++) column[i] = Tile.AIR;
        }
    }

    private RegionPlan plan(int floor, int regionX, int regionZ) {
        return this.plans.computeIfAbsent(Keys.of(floor, regionX, regionZ), key -> new RegionPlan(this.seed, floor, regionX, regionZ));
    }

    private Stairwell stairwell(int lowerFloor, int regionX, int regionZ) {
        return this.stairwells.computeIfAbsent(Keys.of(lowerFloor, regionX, regionZ), key -> Optional.ofNullable(Stairwell.of(this.seed, lowerFloor, regionX, regionZ, this.structures))).orElse(null);
    }
}
