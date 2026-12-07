package dev.backrooms;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;

public final class EndViewDistance {
    public static final int CHUNKS = 10;

    private EndViewDistance() {
    }

    public static void register() {
        ServerLifecycleEvents.SERVER_STARTED.register(EndViewDistance::apply);
    }

    private static void apply(MinecraftServer server) {
        ServerWorld end = server.getWorld(World.END);
        if (end != null) end.getChunkManager().applyViewDistance(CHUNKS);
    }
}
