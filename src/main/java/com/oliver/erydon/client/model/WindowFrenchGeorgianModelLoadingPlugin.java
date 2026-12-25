package com.oliver.erydon.client.model;

import com.oliver.erydon.Erydon;
import com.oliver.erydon.client.profile.ErydonLoadProfiler;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.minecraft.client.util.ModelIdentifier;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;

public final class WindowFrenchGeorgianModelLoadingPlugin implements ModelLoadingPlugin {

    @Override
    public void onInitializeModelLoader(Context pluginContext) {
        DynamicBakedModelCache cache = new DynamicBakedModelCache();
        pluginContext.addModels(extraModels());

        pluginContext.modifyModelAfterBake().register((model, context) -> {
            ModelIdentifier mid = context.topLevelId();
            if (mid == null) {
                return model;
            }

            if (!Erydon.MOD_ID.equals(mid.id().getNamespace()) || !ErydonModelFamilyIndex.isWindowFrenchGeorgianBlock(mid.id().getPath())) {
                return model;
            }

            return cache.wrap(mid, model, wrapped -> new WindowFrenchGeorgianBakedModel(wrapped, mid.id().getPath(), false),
                    ErydonLoadProfiler.customWrapObserver("french_georgian_windows", "inventory".equals(mid.variant())));
        });
    }

    private static List<Identifier> extraModels() {
        List<Identifier> models = new ArrayList<>();
        for (String blockPath : ErydonModelFamilyIndex.get().frenchGeorgianWindows()) {
            for (String suffix : WindowFrenchGeorgianBakedModel.MODEL_SUFFIXES) {
                models.add(WindowFrenchGeorgianBakedModel.modelId(blockPath, suffix));
            }
        }
        return models;
    }
}
