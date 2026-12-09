package com.github.alexthe666.alexsmobs.misc;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.ArrayList;
import java.util.List;

/**
 * 26.4 turned {@code Ingredient} into a thin wrapper around a {@code HolderSet}, so the old
 * {@code new Ingredient.TagValue(tag)} entries have to be flattened into holder sets here.
 * Only call this once registries and tags are available (entity constructors, not static fields).
 */
public final class AMIngredients {

    private AMIngredients() {
    }

    @SafeVarargs
    public static Ingredient ofTags(TagKey<Item>... tags) {
        List<Holder<Item>> holders = new ArrayList<>();
        for (TagKey<Item> tag : tags) {
            BuiltInRegistries.ITEM.getOrThrow(tag).forEach(holders::add);
        }
        return Ingredient.of(HolderSet.direct(holders));
    }
}
