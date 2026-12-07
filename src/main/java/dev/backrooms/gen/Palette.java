package dev.backrooms.gen;

import dev.backrooms.layout.Dir;
import dev.backrooms.layout.Tile;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.util.math.Direction;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class Palette {
    private static final Map<Tile, BlockState> CACHE = new ConcurrentHashMap<>();

    private Palette() {
    }

    public static BlockState of(Tile tile) {
        return CACHE.computeIfAbsent(tile, Palette::create);
    }

    private static BlockState create(Tile tile) {
        return switch (tile.kind) {
            case AIR -> Blocks.AIR.getDefaultState();
            case BEDROCK -> Blocks.BEDROCK.getDefaultState();
            case FILLER, FLOOR -> Blocks.SANDSTONE.getDefaultState();
            case CEILING -> Blocks.SMOOTH_SANDSTONE.getDefaultState();
            case WALL -> Blocks.STRIPPED_BAMBOO_BLOCK.getDefaultState();
            case LIGHT -> Blocks.OCHRE_FROGLIGHT.getDefaultState();
            case STAIR -> Blocks.SANDSTONE_STAIRS.getDefaultState().with(StairsBlock.FACING, direction(tile.dir));
            case DOOR_LOWER -> door(tile.dir, DoubleBlockHalf.LOWER);
            case DOOR_UPPER -> door(tile.dir, DoubleBlockHalf.UPPER);
            case CHAIR -> Blocks.BIRCH_STAIRS.getDefaultState().with(StairsBlock.FACING, direction(tile.dir));
            case TABLE_LEG -> Blocks.BIRCH_FENCE.getDefaultState();
            case TABLE_TOP -> Blocks.BIRCH_PRESSURE_PLATE.getDefaultState();
            case BRIDGE -> Blocks.SMOOTH_STONE.getDefaultState();
            case POOL_TILE -> Blocks.SMOOTH_QUARTZ.getDefaultState();
            case POOL_LIGHT -> Blocks.PEARLESCENT_FROGLIGHT.getDefaultState();
            case WATER -> Blocks.WATER.getDefaultState();
        };
    }

    private static BlockState door(Dir dir, DoubleBlockHalf half) {
        return Blocks.BIRCH_DOOR.getDefaultState().with(DoorBlock.FACING, direction(dir)).with(DoorBlock.HALF, half);
    }

    private static Direction direction(Dir dir) {
        return switch (dir) {
            case NORTH -> Direction.NORTH;
            case SOUTH -> Direction.SOUTH;
            case WEST -> Direction.WEST;
            case EAST -> Direction.EAST;
        };
    }
}
