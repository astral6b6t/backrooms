package dev.backrooms;

import dev.backrooms.exit.ExitEvents;
import dev.backrooms.gen.BackroomsChunkGenerator;
import net.fabricmc.api.ModInitializer;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class BackroomsMod implements ModInitializer {
    public static final String ID = "backrooms";

    @Override
    public void onInitialize() {
        Registry.register(Registries.CHUNK_GENERATOR, Identifier.of(ID, "backrooms"), BackroomsChunkGenerator.CODEC);
        EndViewDistance.register();
        ExitEvents.register();
    }
}
