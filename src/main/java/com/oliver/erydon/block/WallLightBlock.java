package com.oliver.erydon.block;

import net.minecraft.server.network.ServerPlayerEntity;
import com.oliver.erydon.options.OptionPolicy;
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
        if (world.isClient) return ItemActionResult.SUCCESS;
        return player instanceof ServerPlayerEntity server && OptionPolicy.apply(server, pos, state, state.cycle(STYLE))
                ? ItemActionResult.CONSUME : ItemActionResult.FAIL;
    }
}
