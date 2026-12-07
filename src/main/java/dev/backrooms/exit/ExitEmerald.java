package dev.backrooms.exit;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

public final class ExitEmerald {
    private static final String MARKER = "backrooms_exit";

    private ExitEmerald() {
    }

    public static ItemStack create() {
        ItemStack stack = new ItemStack(Items.EMERALD);
        NbtCompound tag = new NbtCompound();
        tag.putBoolean(MARKER, true);
        stack.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(tag));
        stack.set(DataComponentTypes.ITEM_NAME, Text.literal("Way Out").formatted(Formatting.GREEN));
        stack.set(DataComponentTypes.LORE, new LoreComponent(List.of(Text.literal("Right-click to return to the Overworld").formatted(Formatting.GRAY))));
        stack.set(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE, true);
        return stack;
    }

    public static boolean is(ItemStack stack) {
        return stack.isOf(Items.EMERALD) && stack.getOrDefault(DataComponentTypes.CUSTOM_DATA, NbtComponent.DEFAULT).contains(MARKER);
    }

    public static void giveIfMissing(ServerPlayerEntity player) {
        if (player.getInventory().contains(ExitEmerald::is)) return;
        player.getInventory().offerOrDrop(create());
    }
}
