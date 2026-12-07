package dev.backrooms.gen;

import dev.backrooms.layout.ColumnBuilder;
import dev.backrooms.layout.Floors;
import dev.backrooms.layout.Tile;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.Chunk;

public final class ChunkWriter {
    private ChunkWriter() {
    }

    public static void write(Chunk chunk, ColumnBuilder builder) {
        ChunkPos pos = chunk.getPos();
        BlockPos.Mutable cursor = new BlockPos.Mutable();
        for (int localX = 0; localX < 16; localX++) {
            for (int localZ = 0; localZ < 16; localZ++) {
                int x = pos.getStartX() + localX;
                int z = pos.getStartZ() + localZ;
                writeColumn(chunk, builder.build(x, z), cursor, x, z);
            }
        }
    }

    private static void writeColumn(Chunk chunk, Tile[] column, BlockPos.Mutable cursor, int x, int z) {
        for (int i = 0; i < column.length; i++) {
            if (column[i].isAir()) continue;
            chunk.setBlockState(cursor.set(x, Floors.MIN_Y + i, z), Palette.of(column[i]), false);
        }
    }
}
