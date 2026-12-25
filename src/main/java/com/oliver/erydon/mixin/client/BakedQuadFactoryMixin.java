package com.oliver.erydon.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.oliver.erydon.client.model.HorizontalUvLock;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.client.render.model.json.JsonUnbakedModel;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

// 1.21 no longer passes the model ID into BakedQuadFactory. Intercept both
// the culled and unculled quad paths while the JSON model is still available.
@Mixin(JsonUnbakedModel.class)
public abstract class BakedQuadFactoryMixin {
    @Shadow public String id;

    @ModifyExpressionValue(
            method = "bake(Lnet/minecraft/client/render/model/Baker;Lnet/minecraft/client/render/model/json/JsonUnbakedModel;Ljava/util/function/Function;Lnet/minecraft/client/render/model/ModelBakeSettings;Z)Lnet/minecraft/client/render/model/BakedModel;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/model/json/JsonUnbakedModel;createQuad(Lnet/minecraft/client/render/model/json/ModelElement;Lnet/minecraft/client/render/model/json/ModelElementFace;Lnet/minecraft/client/texture/Sprite;Lnet/minecraft/util/math/Direction;Lnet/minecraft/client/render/model/ModelBakeSettings;)Lnet/minecraft/client/render/model/BakedQuad;"),
            require = 2)
    private BakedQuad erydon$projectFlatHorizontalUvs(BakedQuad quad) {
        return id != null && id.startsWith("erydon:") && HorizontalUvLock.shouldProjectAtBake(Identifier.tryParse(id))
                ? HorizontalUvLock.projectFlatHorizontal(quad) : quad;
    }
}
