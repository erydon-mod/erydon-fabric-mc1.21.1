package com.oliver.erydon.block;

import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ItemActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class WallLightBlock extends LightBlock {
    public WallLightBlock(Settings settings) {
        super(settings, Layout.WALL);
    }

    @Override
    protected boolean usesCompactWallStateSchema() {
        return true;
    }

    @Override
    public ItemActionResult onUseWithItem(net.minecraft.item.ItemStack usedStack, BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        var held = player.getStackInHand(hand);
        var lightItem = asItem();
        if (hand == Hand.MAIN_HAND && held.isEmpty() && player.getStackInHand(Hand.OFF_HAND).isOf(lightItem)) {
            return ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!held.isOf(lightItem)) return super.onUseWithItem(usedStack, state, world, pos, player, hand, hit);
        if (player.shouldCancelInteraction()) return ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!world.isClient) world.setBlockState(pos, state.cycle(STYLE), NOTIFY_ALL);
        return ItemActionResult.SUCCESS;
    }
}
