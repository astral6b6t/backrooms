package dev.backrooms.layout;

import java.util.ArrayList;
import java.util.List;

public final class GridLines {
    private static final int MIN_LAST = 3;

    private GridLines() {
    }

    public static int[] split(long seed, int floor, int regionX, int regionZ, int axis, double thinChance) {
        List<Integer> lines = new ArrayList<>();
        lines.add(0);
        int position = 0;
        for (int i = 0; ; i++) {
            int width = width(seed, floor, regionX, regionZ, axis, i, thinChance);
            if (RegionPlan.SIZE - (position + width) < MIN_LAST) break;
            position += width;
            lines.add(position);
        }
        return lines.stream().mapToInt(Integer::intValue).toArray();
    }

    public static int end(int[] lines, int index) {
        return index + 1 < lines.length ? lines[index + 1] : RegionPlan.SIZE;
    }

    private static int width(long seed, int floor, int regionX, int regionZ, int axis, int index, double thinChance) {
        long id = Hash.mix(seed, floor, regionX * 31L + axis, regionZ * 17L + axis, 100 + index);
        if (Hash.unit(id, 1, 0, 0, 19) < thinChance) return Hash.range(id, 2, 0, 0, 19, 3, 4);
        return 6 + 2 * Hash.range(id, 3, 0, 0, 19, 0, 3);
    }
}
