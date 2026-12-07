package dev.backrooms.layout;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public final class RiftLookup {
    private final long seed;
    private final Map<Long, Optional<Rift>> cache = new HashMap<>();

    public RiftLookup(long seed) {
        this.seed = seed;
    }

    public Rift at(int x, int z) {
        int superX = Math.floorDiv(x, Rift.SUPER);
        int superZ = Math.floorDiv(z, Rift.SUPER);
        return this.cache.computeIfAbsent(Keys.of(0, superX, superZ), key -> Optional.ofNullable(Rift.of(this.seed, superX, superZ))).orElse(null);
    }
}
