package dev.backrooms.layout;

import java.util.EnumMap;
import java.util.Map;

public final class Tile {
    public enum Kind {
        AIR,
        BEDROCK,
        FILLER,
        FLOOR,
        CARPET,
        WALL,
        WALL_STRIPE,
        CEILING,
        LIGHT,
        STAIR,
        DOOR_LOWER,
        DOOR_UPPER,
        CHAIR,
        TABLE_LEG,
        TABLE_TOP,
        BRIDGE
    }

    public static final Tile AIR = new Tile(Kind.AIR, null);
    public static final Tile BEDROCK = new Tile(Kind.BEDROCK, null);
    public static final Tile FILLER = new Tile(Kind.FILLER, null);
    public static final Tile FLOOR = new Tile(Kind.FLOOR, null);
    public static final Tile CARPET = new Tile(Kind.CARPET, null);
    public static final Tile WALL = new Tile(Kind.WALL, null);
    public static final Tile WALL_STRIPE = new Tile(Kind.WALL_STRIPE, null);
    public static final Tile CEILING = new Tile(Kind.CEILING, null);
    public static final Tile LIGHT = new Tile(Kind.LIGHT, null);
    public static final Tile TABLE_LEG = new Tile(Kind.TABLE_LEG, null);
    public static final Tile TABLE_TOP = new Tile(Kind.TABLE_TOP, null);
    public static final Tile BRIDGE = new Tile(Kind.BRIDGE, null);

    private static final Map<Kind, Map<Dir, Tile>> DIRECTED = new EnumMap<>(Kind.class);

    static {
        for (Kind kind : new Kind[]{Kind.STAIR, Kind.DOOR_LOWER, Kind.DOOR_UPPER, Kind.CHAIR}) {
            Map<Dir, Tile> byDir = new EnumMap<>(Dir.class);
            for (Dir dir : Dir.values()) byDir.put(dir, new Tile(kind, dir));
            DIRECTED.put(kind, byDir);
        }
    }

    public final Kind kind;
    public final Dir dir;

    private Tile(Kind kind, Dir dir) {
        this.kind = kind;
        this.dir = dir;
    }

    public static Tile directed(Kind kind, Dir dir) {
        return DIRECTED.get(kind).get(dir);
    }

    public boolean isAir() {
        return this.kind == Kind.AIR;
    }
}
