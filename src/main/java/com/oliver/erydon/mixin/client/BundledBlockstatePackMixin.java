package com.oliver.erydon.mixin.client;

import com.mojang.datafixers.util.Pair;
import com.oliver.erydon.Erydon;
import com.oliver.erydon.client.model.MultipartGrouping;
import net.fabricmc.fabric.api.resource.ModResourcePack;
import net.minecraft.client.render.model.BakedModelManager;
import net.minecraft.client.render.model.BlockStatesLoader;
import net.minecraft.resource.Resource;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Map;

@Mixin(BakedModelManager.class)
abstract class BundledBlockstatePackMixin {
    // Check the resource stack before discarded parse failures can obscure an override.
    @Inject(method = "method_45890", at = @At("RETURN"))
    private static void erydon$verifySource(Map.Entry<Identifier, List<Resource>> input,
            CallbackInfoReturnable<Pair<Identifier, List<BlockStatesLoader.SourceTrackedData>>> cir) {
        if (!Erydon.MOD_ID.equals(input.getKey().getNamespace()) || input.getValue().size() != 1) return;
        var resource = input.getValue().getFirst();
        var parsed = cir.getReturnValue().getSecond();
        if (parsed.size() == 1 && Erydon.MOD_ID.equals(resource.getPackId())
                && resource.getPack() instanceof ModResourcePack pack
                && Erydon.MOD_ID.equals(pack.getFabricModMetadata().getId())
                && Erydon.MOD_ID.equals(parsed.getFirst().source())
                && (Object) parsed.getFirst() instanceof MultipartGrouping.Source source) {
            source.erydon$markBundled(input.getKey());
        }
    }
}
