package com.oliver.erydon.client.model;

import com.google.gson.JsonParser;
import com.oliver.erydon.Erydon;
import com.oliver.erydon.block.CopingBlock;
import com.oliver.erydon.block.CopingDesign;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.PreparableModelLoadingPlugin;
import net.fabricmc.fabric.api.renderer.v1.RendererAccess;
import net.minecraft.client.render.model.ModelLoader;
import net.minecraft.client.render.model.ModelRotation;
import net.minecraft.client.util.ModelIdentifier;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;

import java.io.IOException;
import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.Executor;

public final class CopingModelLoadingPlugin implements PreparableModelLoadingPlugin<Map<CopingDesign,Map<CopingBlock.Surface,CopingGeometry>>> {
    public static CompletableFuture<Map<CopingDesign,Map<CopingBlock.Surface,CopingGeometry>>> load(ResourceManager resources, Executor executor) {
        return CompletableFuture.supplyAsync(() -> {
            Map<CopingDesign,Map<CopingBlock.Surface,CopingGeometry>> designs=new EnumMap<>(CopingDesign.class);
            for(CopingDesign design:CopingDesign.values()) {
                Map<CopingBlock.Surface,CopingGeometry> models = new EnumMap<>(CopingBlock.Surface.class);
                for (CopingBlock.Surface surface : CopingBlock.Surface.values()) {
                    if(surface.authoringProfile()!=surface) continue;
                    Identifier id = Identifier.of(Erydon.MOD_ID, "authoring_models/block/coping/"+design.authoringDirectory()+"/"+design.idSuffix()+"_"+surface.asString()+".json");
                    try (var reader=resources.getResource(id).orElseThrow(() -> new IOException("Missing coping model: "+id)).getReader()) {
                        models.put(surface,CopingGeometry.parse(JsonParser.parseReader(reader).getAsJsonObject(),id,surface));
                    } catch (IOException | RuntimeException exception) {
                        throw new IllegalStateException("Cannot load editable coping model "+id,exception);
                    }
                }
                CopingGeometry flat=models.get(CopingBlock.Surface.FLAT);
                for(CopingBlock.Surface surface:CopingBlock.Surface.values()) {
                    if(surface.aligned()) models.put(surface,flat.fitted(surface.fit));
                    else if(surface.authoringProfile()!=surface)
                        models.put(surface,models.get(surface.authoringProfile())
                                .translatedY((float)(surface.high-surface.authoringProfile().high)));
                }
                designs.put(design,Map.copyOf(models));
            }
            return Map.copyOf(designs);
        },executor);
    }

    // Parallel bake callbacks share wrappers only for this resource reload.
    static ConcurrentMap<String, CopingBakedModel> newWrapperCache() {
        return new ConcurrentHashMap<>();
    }

    @Override public void onInitializeModelLoader(Map<CopingDesign,Map<CopingBlock.Surface,CopingGeometry>> models, ModelLoadingPlugin.Context context) {
        boolean canMesh = RendererAccess.INSTANCE.getRenderer() != null;
        var wrappers = newWrapperCache();
        context.modifyModelAfterBake().register((model, modification) -> {
            ModelIdentifier id = modification.topLevelId();
            if (id == null || !Erydon.MOD_ID.equals(id.id().getNamespace())) return model;
            CopingDesign design=CopingDesign.fromBlockPath(id.id().getPath());
            if(design==null) return model;
            if (model == null) return null;
            // The authored carrier is empty. Show the missing model instead
            // of throwing on a chunk worker or leaving an invisible solid.
            if (!canMesh) return modification.baker().bake(ModelLoader.MISSING_ID, ModelRotation.X0_Y0);
            String key=id.id().getPath()+("inventory".equals(id.variant()) ? "/item" : "/placed");
            return wrappers.computeIfAbsent(key,ignored -> new CopingBakedModel(model,models.get(design)));
        });
    }
}
