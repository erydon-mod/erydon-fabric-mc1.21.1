package com.oliver.erydon.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.oliver.erydon.Erydon;
import com.oliver.erydon.client.model.MultipartGrouping;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.model.BlockStatesLoader;
import net.minecraft.client.render.model.MultipartUnbakedModel;
import net.minecraft.state.StateManager;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;
import java.util.Map;

@Mixin(BlockStatesLoader.class)
abstract class GroupingLoadMixin {
    @Shadow @Final private Map<Identifier, List<BlockStatesLoader.SourceTrackedData>> blockStates;

    @WrapMethod(method = "loadBlockStates")
    private void erydon$scope(Identifier id, StateManager<Block, BlockState> manager, Operation<Void> original) {
        boolean bundled = false;
        if (Erydon.MOD_ID.equals(id.getNamespace())) {
            var file = BlockStatesLoader.FINDER.toResourcePath(id);
            var stack = blockStates.get(file);
            bundled = stack != null && stack.size() == 1
                    && (Object) stack.getFirst() instanceof MultipartGrouping.Source source
                    && file.equals(source.erydon$bundledFile());
        }
        MultipartGrouping.load(manager, bundled, () -> original.call(id, manager));
    }

    @ModifyExpressionValue(method = "loadBlockStates", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/render/model/json/ModelVariantMap;getMultipartModel()Lnet/minecraft/client/render/model/MultipartUnbakedModel;"))
    private MultipartUnbakedModel erydon$watchComponents(MultipartUnbakedModel model) {
        MultipartGrouping.observe(model);
        return model;
    }
}
