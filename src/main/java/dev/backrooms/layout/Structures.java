package dev.backrooms.layout;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class Structures {
    private static final int TUNNEL_REACH = 4;

    private final long seed;
    private final Map<Long, Optional<Rift>> rifts = new HashMap<>();
    private final Map<Long, Optional<PoolHall>> pools = new HashMap<>();
    private final Map<Long, Optional<Pit>> pits = new HashMap<>();
    private final Map<Long, Optional<Tunnel>> tunnels = new HashMap<>();
    private final Map<Long, Optional<FlatExpanse>> flats = new HashMap<>();

    public Structures(long seed) {
        this.seed = seed;
    }

    public Rift riftAt(int x, int z) {
        return this.rift(Math.floorDiv(x, Rift.SUPER), Math.floorDiv(z, Rift.SUPER));
    }

    public PoolHall poolAt(int x, int z) {
        PoolHall pool = this.pool(PoolHall.cellOf(x), PoolHall.cellOf(z));
        return pool != null && pool.box.contains(x, z) ? pool : null;
    }

    public boolean isFlat(int x, int z) {
        int cellX = FlatExpanse.cellOf(x);
        int cellZ = FlatExpanse.cellOf(z);
        FlatExpanse flat = this.flats.computeIfAbsent(Keys.of(0, cellX, cellZ), key -> Optional.ofNullable(FlatExpanse.of(this.seed, cellX, cellZ))).orElse(null);
        return flat != null && flat.box.contains(x, z);
    }

    public Pit pitAt(int x, int z) {
        Pit pit = this.pit(Math.floorDiv(x, RegionPlan.SIZE), Math.floorDiv(z, RegionPlan.SIZE));
        return pit != null && pit.box.contains(x, z) ? pit : null;
    }

    public List<Tunnel> tunnelsAt(int x, int z) {
        List<Tunnel> found = new ArrayList<>(1);
        int superX = Math.floorDiv(x, Rift.SUPER);
        int superZ = Math.floorDiv(z, Rift.SUPER);
        for (int offset = -TUNNEL_REACH; offset <= TUNNEL_REACH; offset++) {
            this.addIfCovering(found, this.tunnel(superX + offset, superZ), x, z);
            if (offset != 0) this.addIfCovering(found, this.tunnel(superX, superZ + offset), x, z);
        }
        return found;
    }

    public boolean isBlocked(Box box) {
        return box.intersects(Box.ARRIVAL) || this.riftIntersects(box) || this.poolIntersects(box);
    }

    public boolean riftIntersects(Box box) {
        for (int sx = Math.floorDiv(box.minX(), Rift.SUPER); sx <= Math.floorDiv(box.maxX(), Rift.SUPER); sx++) {
            for (int sz = Math.floorDiv(box.minZ(), Rift.SUPER); sz <= Math.floorDiv(box.maxZ(), Rift.SUPER); sz++) {
                Rift rift = this.rift(sx, sz);
                if (rift != null && rift.bounds().intersects(box)) return true;
            }
        }
        return false;
    }

    public boolean poolIntersects(Box box) {
        for (int cx = PoolHall.cellOf(box.minX()); cx <= PoolHall.cellOf(box.maxX()); cx++) {
            for (int cz = PoolHall.cellOf(box.minZ()); cz <= PoolHall.cellOf(box.maxZ()); cz++) {
                PoolHall pool = this.pool(cx, cz);
                if (pool != null && pool.box.intersects(box)) return true;
            }
        }
        return false;
    }

    public boolean pitIntersects(Box box) {
        for (int rx = Math.floorDiv(box.minX(), RegionPlan.SIZE); rx <= Math.floorDiv(box.maxX(), RegionPlan.SIZE); rx++) {
            for (int rz = Math.floorDiv(box.minZ(), RegionPlan.SIZE); rz <= Math.floorDiv(box.maxZ(), RegionPlan.SIZE); rz++) {
                Pit pit = this.pit(rx, rz);
                if (pit != null && pit.box.intersects(box)) return true;
            }
        }
        return false;
    }

    private void addIfCovering(List<Tunnel> found, Tunnel tunnel, int x, int z) {
        if (tunnel != null && tunnel.mayCover(x, z)) found.add(tunnel);
    }

    private Rift rift(int superX, int superZ) {
        return this.rifts.computeIfAbsent(Keys.of(0, superX, superZ), key -> Optional.ofNullable(Rift.of(this.seed, superX, superZ))).orElse(null);
    }

    private PoolHall pool(int cellX, int cellZ) {
        return this.pools.computeIfAbsent(Keys.of(0, cellX, cellZ), key -> Optional.ofNullable(PoolHall.of(this.seed, cellX, cellZ, this))).orElse(null);
    }

    private Pit pit(int regionX, int regionZ) {
        return this.pits.computeIfAbsent(Keys.of(0, regionX, regionZ), key -> Optional.ofNullable(Pit.of(this.seed, regionX, regionZ, this))).orElse(null);
    }

    private Tunnel tunnel(int superX, int superZ) {
        return this.tunnels.computeIfAbsent(Keys.of(0, superX, superZ), key -> Optional.ofNullable(Tunnel.of(this.seed, superX, superZ, this))).orElse(null);
    }
}
