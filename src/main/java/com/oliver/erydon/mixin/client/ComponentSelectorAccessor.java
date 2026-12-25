package com.oliver.erydon.mixin.client;

import net.minecraft.client.render.model.json.MultipartModelComponent;
import net.minecraft.client.render.model.json.MultipartModelSelector;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(MultipartModelComponent.class)
public interface ComponentSelectorAccessor {
    @Accessor("selector") MultipartModelSelector erydon$selector();
}
