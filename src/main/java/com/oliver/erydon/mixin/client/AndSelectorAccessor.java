package com.oliver.erydon.mixin.client;

import net.minecraft.client.render.model.json.AndMultipartModelSelector;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AndMultipartModelSelector.class)
public interface AndSelectorAccessor {
    @Accessor("selectors") Iterable<?> erydon$andChildren();
}
