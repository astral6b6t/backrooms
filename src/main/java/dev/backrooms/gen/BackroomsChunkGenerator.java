package dev.backrooms.gen;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.backrooms.BackroomsMod;
import dev.backrooms.layout.ColumnBuilder;
import dev.backrooms.layout.Floors;
import dev.backrooms.layout.Tile;
import net.minecraft.block.BlockState;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ChunkRegion;
import net.minecraft.world.HeightLimitView;
import net.minecraft.world.Heightmap;
import net.minecraft.world.biome.source.BiomeAccess;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.chunk.Blender;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import net.minecraft.world.gen.chunk.VerticalBlockSample;
import net.minecraft.world.gen.noise.NoiseConfig;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class BackroomsChunkGenerator extends ChunkGenerator {
    public static final MapCodec<BackroomsChunkGenerator> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(BiomeSource.CODEC.fieldOf("biome_source").forGetter(ChunkGenerator::getBiomeSource)).apply(instance, instance.stable(BackroomsChunkGenerator::new)));
    private static final Identifier SEED_ID = Identifier.of(BackroomsMod.ID, "layout");

    public BackroomsChunkGenerator(BiomeSource biomeSource) {
        super(biomeSource);
    }

    @Override
    public MapCodec<? extends ChunkGenerator> getCodec() {
        return CODEC;
    }

    @Override
    public CompletableFuture<Chunk> populateNoise(Blender blender, NoiseConfig noiseConfig, StructureAccessor structureAccessor, Chunk chunk) {
        ChunkWriter.write(chunk, builder(noiseConfig));
        return CompletableFuture.completedFuture(chunk);
    }

    @Override
    public void carve(ChunkRegion chunkRegion, long seed, NoiseConfig noiseConfig, BiomeAccess biomeAccess, StructureAccessor structureAccessor, Chunk chunk, GenerationStep.Carver carverStep) {
    }

    @Override
    public void buildSurface(ChunkRegion region, StructureAccessor structures, NoiseConfig noiseConfig, Chunk chunk) {
    }

    @Override
    public void populateEntities(ChunkRegion region) {
    }

    @Override
    public int getWorldHeight() {
        return Floors.HEIGHT;
    }

    @Override
    public int getSeaLevel() {
        return Floors.MIN_Y;
    }

    @Override
    public int getMinimumY() {
        return Floors.MIN_Y;
    }

    @Override
    public int getHeight(int x, int z, Heightmap.Type heightmap, HeightLimitView world, NoiseConfig noiseConfig) {
        Tile[] column = builder(noiseConfig).build(x, z);
        for (int i = column.length - 1; i >= 0; i--) {
            if (heightmap.getBlockPredicate().test(Palette.of(column[i]))) return Floors.MIN_Y + i + 1;
        }
        return world.getBottomY();
    }

    @Override
    public VerticalBlockSample getColumnSample(int x, int z, HeightLimitView world, NoiseConfig noiseConfig) {
        Tile[] column = builder(noiseConfig).build(x, z);
        BlockState[] states = new BlockState[column.length];
        for (int i = 0; i < column.length; i++) states[i] = Palette.of(column[i]);
        return new VerticalBlockSample(Floors.MIN_Y, states);
    }

    @Override
    public void getDebugHudText(List<String> text, NoiseConfig noiseConfig, BlockPos pos) {
        int floor = Floors.floorAt(pos.getY());
        text.add("Backrooms floor " + floor + ", zone " + builder(noiseConfig).zoneAt(floor, pos.getX(), pos.getZ()));
    }

    private static ColumnBuilder builder(NoiseConfig noiseConfig) {
        return new ColumnBuilder(noiseConfig.getOrCreateRandomDeriver(SEED_ID).split(0, 0, 0).nextLong());
    }
}
