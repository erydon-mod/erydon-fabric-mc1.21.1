package com.oliver.erydon.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.oliver.erydon.Erydon;
import com.oliver.erydon.item.ErydonBlockCategories;
import com.oliver.erydon.item.ErydonBlockItem;
import net.minecraft.client.search.SearchManager;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.stream.Stream;

/** 1.21 indexes with a registry-backed context, so a null world no longer identifies a search. */
@Mixin(SearchManager.class)
abstract class CreativeSearchMixin {
    @ModifyReturnValue(method = "method_60365", at = @At("RETURN"))
    private static Stream<Text> erydon$searchTerms(Stream<Text> original, Item.TooltipContext context,
                                                   TooltipType type, ItemStack stack) {
        if (!type.isCreative() || context == Item.TooltipContext.DEFAULT
                || !(stack.getItem() instanceof ErydonBlockItem)) return original;
        var id = Registries.ITEM.getId(stack.getItem());
        if (!Erydon.MOD_ID.equals(id.getNamespace())) return original;
        return Stream.concat(original, ErydonBlockCategories.searchTerms(id.getPath()).stream().map(Text::literal));
    }
}
