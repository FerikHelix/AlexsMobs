package com.github.alexthe666.alexsmobs.misc;

import com.github.alexthe666.alexsmobs.AlexsMobs;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * Resolves tag-backed ingredients through the live item registry, replacing the
 * removed {@code Ingredient.of(TagKey)} helper.
 *
 * <p>Datapack tags bind after mod loading, so callers must not resolve tags from
 * static initializers. If a tag is not bound yet, an (unbound) named holder set
 * is returned instead of an empty ingredient, which 26.4 rejects outright.
 */
public final class AMIngredientUtil {

    private AMIngredientUtil() {
    }

    public static Ingredient of(TagKey<Item> tag) {
        HolderSet.Named<Item> named = BuiltInRegistries.ITEM.getTags()
            .filter(holderSet -> holderSet.key().equals(tag))
            .findFirst()
            .orElse(null);
        if (named == null) {
            AlexsMobs.LOGGER.warn("Item tag {} is not bound yet; ingredient will stay empty", tag.location());
            named = HolderSet.emptyNamed(BuiltInRegistries.ITEM, tag);
        }
        return Ingredient.of(named);
    }
}
