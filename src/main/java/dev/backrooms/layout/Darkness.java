package dev.backrooms.layout;

public final class Darkness {
    private static final int SCALE = 448;
    private static final int DETAIL_SCALE = SCALE / 4;
    private static final double DETAIL_WEIGHT = 0.2;
    private static final double THRESHOLD = 0.72;
    private static final Box ALWAYS_LIT = Box.ARRIVAL.grow(64);

    private Darkness() {
    }

    public static boolean isDark(long seed, int x, int z) {
        if (ALWAYS_LIT.contains(x, z)) return false;
        return value(seed, x, z) > THRESHOLD;
    }

    public static double value(long seed, int x, int z) {
        double base = layer(seed, x, z, SCALE, 95);
        double detail = layer(seed, x, z, DETAIL_SCALE, 96);
        return (base + DETAIL_WEIGHT * detail) / (1 + DETAIL_WEIGHT);
    }

    private static double layer(long seed, int x, int z, int scale, int salt) {
        int gx = Math.floorDiv(x, scale);
        int gz = Math.floorDiv(z, scale);
        double fx = smooth((double) (x - gx * scale) / scale);
        double fz = smooth((double) (z - gz * scale) / scale);
        double top = lerp(corner(seed, gx, gz, salt), corner(seed, gx + 1, gz, salt), fx);
        double bottom = lerp(corner(seed, gx, gz + 1, salt), corner(seed, gx + 1, gz + 1, salt), fx);
        return lerp(top, bottom, fz);
    }

    private static double corner(long seed, int gx, int gz, int salt) {
        return Hash.unit(seed, gx, gz, 0, salt);
    }

    private static double smooth(double t) {
        return t * t * (3 - 2 * t);
    }

    private static double lerp(double a, double b, double t) {
        return a + (b - a) * t;
    }
}
