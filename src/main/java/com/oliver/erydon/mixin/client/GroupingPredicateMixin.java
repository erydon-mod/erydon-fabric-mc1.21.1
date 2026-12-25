package com.oliver.erydon.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.oliver.erydon.client.model.MultipartGrouping;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.model.json.MultipartModelComponent;
import net.minecraft.state.StateManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.Predicate;

@Mixin(targets = "net.minecraft.client.render.model.BlockStatesLoader$ModelDefinition")
abstract class GroupingPredicateMixin {
    @WrapOperation(method = "method_21610", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/render/model/json/MultipartModelComponent;getPredicate(Lnet/minecraft/state/StateManager;)Ljava/util/function/Predicate;"))
    private static Predicate<BlockState> erydon$prepared(MultipartModelComponent component,
            StateManager<Block, BlockState> manager, Operation<Predicate<BlockState>> original) {
        return MultipartGrouping.get(component, manager, original);
    }
}
