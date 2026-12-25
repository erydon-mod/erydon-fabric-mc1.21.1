package com.oliver.erydon.mixin.client;

import com.oliver.erydon.client.model.MultipartGrouping;
import net.minecraft.client.render.model.BlockStatesLoader;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(BlockStatesLoader.SourceTrackedData.class)
abstract class BundledBlockstateSourceMixin implements MultipartGrouping.Source {
    @Unique private Identifier erydon$file;

    @Override public void erydon$markBundled(Identifier file) { erydon$file = file; }
    @Override public Identifier erydon$bundledFile() { return erydon$file; }
}
