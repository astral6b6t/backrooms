package dev.backrooms.gen;

import dev.backrooms.layout.ColumnBuilder;
import dev.backrooms.layout.Floors;
import dev.backrooms.layout.Tile;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkSection;

import java.util.EnumSet;

public final class ChunkWriter {
    private static final EnumSet<Heightmap.Type> HEIGHTMAPS = EnumSet.of(Heightmap.Type.OCEAN_FLOOR_WG, Heightmap.Type.WORLD_SURFACE_WG);

    private ChunkWriter() {
    }

    public static void write(Chunk chunk, ColumnBuilder builder) {
        ChunkPos pos = chunk.getPos();
        ChunkSection[] sections = chunk.getSectionArray();
        for (ChunkSection section : sections) section.lock();
        try {
            for (int localX = 0; localX < 16; localX++) {
                for (int localZ = 0; localZ < 16; localZ++) writeColumn(chunk, builder.build(pos.getStartX() + localX, pos.getStartZ() + localZ), localX, localZ);
            }
        } finally {
            for (ChunkSection section : sections) section.unlock();
        }
        Heightmap.populateHeightmaps(chunk, HEIGHTMAPS);
    }

    private static void writeColumn(Chunk chunk, Tile[] column, int localX, int localZ) {
        for (int i = 0; i < column.length; i++) {
            if (column[i].isAir()) continue;
            int y = Floors.MIN_Y + i;
            chunk.getSection(chunk.getSectionIndex(y)).setBlockState(localX, y & 15, localZ, Palette.of(column[i]), false);
        }
    }
}
