package com.oliver.erydon.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.SimpleRegistry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

/** Keep Fabric's registered aliases visible to structure palettes and command lookups. */
@Mixin(SimpleRegistry.class)
public abstract class LegacyRegistryKeyMixin<T> {
    @Shadow public abstract Optional<RegistryEntry.Reference<T>> getEntry(Identifier id);

    // On 1.21.1 the read-only wrapper calls the RegistryKey overload, which reads
    // the key map directly. Fabric registry sync 5.3.2 aliases the Identifier overload.
    @ModifyReturnValue(method = "getEntry(Lnet/minecraft/registry/RegistryKey;)Ljava/util/Optional;",
            at = @At("RETURN"), require = 1)
    private Optional<RegistryEntry.Reference<T>> erydon$resolveLegacyKey(
            Optional<RegistryEntry.Reference<T>> entry, RegistryKey<T> key) {
        if (entry.isPresent() || key == null || !"erydon".equals(key.getValue().getNamespace())
                || !(key.isOf(RegistryKeys.BLOCK) || key.isOf(RegistryKeys.ITEM))) return entry;
        return getEntry(key.getValue());
    }
}
