package com.oliver.erydon.client.model;

import com.oliver.erydon.Erydon;
import com.oliver.erydon.client.profile.ErydonLoadProfiler;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.minecraft.client.util.ModelIdentifier;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;

public final class SurroundModelLoadingPlugin implements ModelLoadingPlugin {

    @Override
    public void onInitializeModelLoader(Context pluginContext) {
        DynamicBakedModelCache cache = new DynamicBakedModelCache();
        pluginContext.addModels(extraModels());

        pluginContext.modifyModelAfterBake().register((model, context) -> {
            ModelIdentifier mid = context.topLevelId();
            if (mid == null) {
                return model;
            }

            if (!Erydon.MOD_ID.equals(mid.id().getNamespace()) || !ErydonModelFamilyIndex.isSurroundBlock(mid.id().getPath())) {
                return model;
            }

            return cache.wrap(mid, model, SurroundBakedModel::new,
                    ErydonLoadProfiler.customWrapObserver("surrounds", "inventory".equals(mid.variant())));
        });
    }

    private static List<Identifier> extraModels() {
        List<Identifier> models = new ArrayList<>();
        for (String blockPath : ErydonModelFamilyIndex.get().surrounds()) {
            for (String suffix : SurroundBakedModel.modelSuffixes(blockPath)) {
                models.add(SurroundBakedModel.modelId(blockPath, suffix));
            }
        }
        return models;
    }
}
