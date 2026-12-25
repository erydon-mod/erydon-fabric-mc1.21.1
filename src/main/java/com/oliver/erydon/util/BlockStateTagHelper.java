package com.oliver.erydon.util;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.BlockStateComponent;
import net.minecraft.component.type.DebugStickStateComponent;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.state.property.Property;

public final class BlockStateTagHelper {
    private BlockStateTagHelper() {}

    public static boolean hasBlockStateTag(ItemStack stack) {
        return stack.getItem() instanceof BlockItem && stack.contains(DataComponentTypes.BLOCK_STATE);
    }

    public static BlockState applyBlockStateTag(BlockState state, ItemStack stack) {
        return hasBlockStateTag(stack) ? stack.get(DataComponentTypes.BLOCK_STATE).applyToState(state) : state;
    }

    public static NbtCompound customData(ItemStack stack) {
        return stack.getOrDefault(DataComponentTypes.CUSTOM_DATA, NbtComponent.DEFAULT).copyNbt();
    }

    public static String debugProperty(ItemStack stack, Block block) {
        Property<?> property = stack.getOrDefault(DataComponentTypes.DEBUG_STICK_STATE,
                DebugStickStateComponent.DEFAULT).properties().get(block.getRegistryEntry());
        return property == null ? "" : property.getName();
    }

    public static void selectProperty(ItemStack stack, Block block, Property<?> property) {
        stack.apply(DataComponentTypes.DEBUG_STICK_STATE, DebugStickStateComponent.DEFAULT,
                selection -> selection.with(block.getRegistryEntry(), property));
    }
}
