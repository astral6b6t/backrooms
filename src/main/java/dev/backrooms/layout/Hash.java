package dev.backrooms.layout;

public final class Hash {
    private Hash() {
    }

    public static long mix(long seed, long a, long b, long c, long salt) {
        long h = seed ^ 0x9E3779B97F4A7C15L;
        h = step(h, a);
        h = step(h, b);
        h = step(h, c);
        return step(h, salt);
    }

    public static double unit(long seed, long a, long b, long c, long salt) {
        return (mix(seed, a, b, c, salt) >>> 11) * 0x1.0p-53;
    }

    public static int range(long seed, long a, long b, long c, long salt, int min, int max) {
        return min + (int) (unit(seed, a, b, c, salt) * (max - min + 1));
    }

    private static long step(long h, long value) {
        long x = h ^ (value * 0xBF58476D1CE4E5B9L);
        x = Long.rotateLeft(x, 31) * 0x94D049BB133111EBL;
        return x ^ (x >>> 29);
    }
}
