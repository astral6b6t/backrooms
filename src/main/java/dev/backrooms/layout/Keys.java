package dev.backrooms.layout;

public final class Keys {
    private static final long MASK = 0xFFFFFL;

    private Keys() {
    }

    public static long of(int a, int b, int c) {
        return ((a & MASK) << 40) | ((b & MASK) << 20) | (c & MASK);
    }
}
