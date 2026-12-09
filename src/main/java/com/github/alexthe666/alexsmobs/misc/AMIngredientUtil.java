package com.github.alexthe666.alexsmobs.misc;

import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * Resolves tag-backed ingredients through the live item registry, replacing the
 * removed {@code Ingredient.of(TagKey)} helper.
 */
public final class AMIngredientUtil {

    private AMIngredientUtil() {
    }

    public static Ingredient of(TagKey<Item> tag) {
        HolderSet.Named<Item> named = BuiltInRegistries.ITEM.getTags()
            .filter(holderSet -> holderSet.key().equals(tag))
            .findFirst()
            .orElse(null);
        return named != null ? Ingredient.of(named) : Ingredient.of(HolderSet.empty());
    }
}
