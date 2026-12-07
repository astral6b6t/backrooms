package dev.backrooms.exit;

import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class ExitEvents {
    private ExitEvents() {
    }

    public static void register() {
        ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((player, origin, destination) -> giveInEnd(player));
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> giveInEnd(newPlayer));
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> giveInEnd(handler.player));
        UseItemCallback.EVENT.register(ExitEvents::use);
    }

    private static void giveInEnd(ServerPlayerEntity player) {
        if (player.getWorld().getRegistryKey() == World.END) ExitEmerald.giveIfMissing(player);
    }

    private static TypedActionResult<ItemStack> use(PlayerEntity player, World world, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);
        if (!ExitEmerald.is(stack) || world.getRegistryKey() != World.END) return TypedActionResult.pass(stack);
        if (!(player instanceof ServerPlayerEntity serverPlayer)) return TypedActionResult.success(stack);
        ServerWorld overworld = serverPlayer.getServer().getOverworld();
        BlockPos spawn = overworld.getSpawnPos();
        stack.decrement(1);
        serverPlayer.teleport(overworld, spawn.getX() + 0.5, spawn.getY(), spawn.getZ() + 0.5, serverPlayer.getYaw(), serverPlayer.getPitch());
        overworld.playSound(null, spawn, SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 1f, 1f);
        return TypedActionResult.success(stack);
    }
}
