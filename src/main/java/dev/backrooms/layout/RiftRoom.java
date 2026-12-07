package dev.backrooms.layout;

public final class RiftRoom {
    private static final int BACK = Rift.ROOM_DEPTH - 1;
    private static final int DOOR = 3;
    private static final int TABLE = 4;
    private static final int LIGHT_OFFSET = 3;
    private static final int LIGHT_FROM = 1;
    private static final int LIGHT_TO = 4;

    private RiftRoom() {
    }

    public static void write(Tile[] column, int floorY, int depth, int offset, Dir away, boolean dark) {
        int base = floorY - Floors.MIN_Y;
        column[base] = Tile.FLOOR;
        column[base + 5] = !dark && offset == LIGHT_OFFSET && depth >= LIGHT_FROM && depth <= LIGHT_TO ? Tile.LIGHT : Tile.CEILING;
        if (offset == 0 || offset == Rift.ROOM_PERIOD - 1) {
            fill(column, base + 1, base + 4, Tile.WALL);
            return;
        }
        if (depth == BACK) {
            writeBackWall(column, base, offset, away);
            return;
        }
        fill(column, base + 1, base + 4, Tile.AIR);
        if (offset == TABLE && depth == BACK - 2) {
            column[base + 1] = Tile.TABLE_LEG;
            column[base + 2] = Tile.TABLE_TOP;
        }
        if (offset == TABLE && depth == BACK - 1) column[base + 1] = Tile.directed(Tile.Kind.CHAIR, away);
    }

    private static void writeBackWall(Tile[] column, int base, int offset, Dir away) {
        fill(column, base + 1, base + 4, Tile.WALL);
        if (offset != DOOR) return;
        column[base + 1] = Tile.directed(Tile.Kind.DOOR_LOWER, away);
        column[base + 2] = Tile.directed(Tile.Kind.DOOR_UPPER, away);
    }

    private static void fill(Tile[] column, int from, int to, Tile tile) {
        for (int i = from; i <= to; i++) column[i] = tile;
    }
}
