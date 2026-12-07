package dev.backrooms.layout;

public final class Rift {
    public enum Part {
        NONE,
        SERVICE,
        ROOM,
        GAP
    }

    public static final int SUPER = 1024;
    public static final int GAP = 32;
    public static final int ROOM_DEPTH = 7;
    public static final int SERVICE = 2;
    public static final int ACROSS = 2 * (ROOM_DEPTH + SERVICE) + GAP;
    public static final int ROOM_PERIOD = 8;
    public static final int BRIDGE_FLOOR = 13;
    private static final double CHANCE = 0.6;
    private static final int MIN_LENGTH = 400;
    private static final int MAX_LENGTH = 600;
    private static final int MARGIN = 50;
    private static final int ARRIVAL_CLEARANCE = 300;
    private static final int END_JITTER = 6;

    private final long seed;
    private final boolean alongX;
    private final int alongStart;
    private final int acrossStart;
    private final int length;
    private final int bridgeStart;

    private Rift(long seed, boolean alongX, int alongStart, int acrossStart, int length) {
        this.seed = seed;
        this.alongX = alongX;
        this.alongStart = alongStart;
        this.acrossStart = acrossStart;
        this.length = length;
        this.bridgeStart = (length / 2 / ROOM_PERIOD) * ROOM_PERIOD + 2;
    }

    public static Rift of(long seed, int superX, int superZ) {
        if (Hash.unit(seed, superX, superZ, 0, 21) >= CHANCE) return null;
        boolean alongX = Hash.unit(seed, superX, superZ, 0, 22) < 0.5;
        int length = Hash.range(seed, superX, superZ, 0, 23, MIN_LENGTH, MAX_LENGTH);
        int superAlong = alongX ? superX : superZ;
        int superAcross = alongX ? superZ : superX;
        int alongStart = superAlong * SUPER + MARGIN + Hash.range(seed, superX, superZ, 0, 24, 0, SUPER - 2 * MARGIN - length);
        int acrossStart = superAcross * SUPER + MARGIN + Hash.range(seed, superX, superZ, 0, 25, 0, SUPER - 2 * MARGIN - ACROSS);
        Rift rift = new Rift(seed, alongX, alongStart, acrossStart, length);
        return rift.isNearArrival() ? null : rift;
    }

    public Box bounds() {
        int alongEnd = this.alongStart + this.length - 1;
        int acrossEnd = this.acrossStart + ACROSS - 1;
        if (this.alongX) return new Box(this.alongStart, this.acrossStart, alongEnd, acrossEnd);
        return new Box(this.acrossStart, this.alongStart, acrossEnd, alongEnd);
    }

    public boolean within(int x, int z) {
        int along = this.along(x, z);
        int across = this.across(x, z);
        return along >= 0 && along < this.length && across >= 0 && across < ACROSS;
    }

    public Part part(int floor, int x, int z) {
        if (!this.within(x, z)) return Part.NONE;
        int along = this.along(x, z);
        if (along < this.start(floor) || along >= this.end(floor)) return Part.NONE;
        int across = this.across(x, z);
        if (across < SERVICE || across >= ACROSS - SERVICE) return Part.SERVICE;
        if (across < SERVICE + ROOM_DEPTH || across >= ACROSS - SERVICE - ROOM_DEPTH) return Part.ROOM;
        return Part.GAP;
    }

    public boolean isBridge(int floor, int x, int z) {
        int along = this.along(x, z);
        return floor == BRIDGE_FLOOR && along >= this.bridgeStart && along < this.bridgeStart + 3;
    }

    public int serviceStep(int floor, int x, int z) {
        if (floor < Floors.LOWEST || floor >= Floors.HIGHEST || this.part(floor, x, z) != Part.SERVICE) return -1;
        int a = this.along(x, z) - this.serviceStairStart(floor);
        if (a < 2 || a > Stairwell.STEPS + 1) return -1;
        return a - 2;
    }

    public Dir serviceAscent() {
        return Dir.along(this.alongX, true);
    }

    public int roomDepth(int x, int z) {
        int across = this.across(x, z);
        if (this.isNearSide(x, z)) return SERVICE + ROOM_DEPTH - 1 - across;
        return across - (ACROSS - SERVICE - ROOM_DEPTH);
    }

    public int roomOffset(int x, int z) {
        return Math.floorMod(this.along(x, z), ROOM_PERIOD);
    }

    public Dir awayFromGap(int x, int z) {
        return Dir.along(!this.alongX, !this.isNearSide(x, z));
    }

    private boolean isNearSide(int x, int z) {
        return this.across(x, z) < ACROSS / 2;
    }

    private int serviceStairStart(int floor) {
        return Math.floorMod(floor, 2) == 0 ? this.length / 4 : this.length * 3 / 4;
    }

    private int start(int floor) {
        return Hash.range(this.seed, floor, this.alongStart, this.acrossStart, 26, 0, END_JITTER);
    }

    private int end(int floor) {
        return this.length - Hash.range(this.seed, floor, this.alongStart, this.acrossStart, 27, 0, END_JITTER);
    }

    private int along(int x, int z) {
        return (this.alongX ? x : z) - this.alongStart;
    }

    private int across(int x, int z) {
        return (this.alongX ? z : x) - this.acrossStart;
    }

    private boolean isNearArrival() {
        int arrivalAlong = this.along(Floors.ARRIVAL_X, Floors.ARRIVAL_Z);
        int arrivalAcross = this.across(Floors.ARRIVAL_X, Floors.ARRIVAL_Z);
        boolean alongNear = arrivalAlong > -ARRIVAL_CLEARANCE && arrivalAlong < this.length + ARRIVAL_CLEARANCE;
        boolean acrossNear = arrivalAcross > -ARRIVAL_CLEARANCE && arrivalAcross < ACROSS + ARRIVAL_CLEARANCE;
        return alongNear && acrossNear;
    }
}
