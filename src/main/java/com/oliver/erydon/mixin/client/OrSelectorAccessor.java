package com.oliver.erydon.mixin.client;

import net.minecraft.client.render.model.json.OrMultipartModelSelector;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(OrMultipartModelSelector.class)
public interface OrSelectorAccessor {
    @Accessor("selectors") Iterable<?> erydon$orChildren();
}
