package com.github.alexthe666.alexsmobs.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

/**
 * 26.4 data-component replacements for the removed {@code ArmorItem} / tool item classes.
 */
public final class AMItemUtil {

    private AMItemUtil() {
    }

    public static Equippable equippable(ItemStack stack) {
        return stack.get(DataComponents.EQUIPPABLE);
    }

    public static boolean isArmorForSlot(ItemStack stack, EquipmentSlot slot) {
        Equippable equippable = equippable(stack);
        return equippable != null && equippable.slot() == slot;
    }

    public static boolean isShovel(ItemStack stack) {
        return stack.is(ItemTags.SHOVELS);
    }

    /** Legacy armor texture path derived from the equippable asset id (or the item id). */
    public static Identifier armorTexture(ItemStack stack, String type) {
        Identifier materialName;
        Equippable equippable = equippable(stack);
        if (equippable != null && equippable.assetId().isPresent()) {
            materialName = equippable.assetId().get().identifier();
        } else {
            materialName = BuiltInRegistries.ITEM.getKey(stack.getItem());
        }
        String domain = materialName.getNamespace();
        String texture = materialName.getPath();
        return Identifier.parse(String.format("%s:textures/models/armor/%s_layer_%d%s.png", domain, texture, 1,
                type == null ? "" : String.format("_%s", type)));
    }

    /**
     * 26.4 replacement for {@code ItemHandlerHelper.insertItem}: inserts as much of the stack
     * as the handler accepts (stacking into existing piles first) and returns the remainder.
     * With {@code simulate} the surrounding transaction is rolled back.
     */
    public static ItemStack insertIntoHandler(ResourceHandler<ItemResource> handler, ItemStack stack, boolean simulate) {
        if (handler == null || stack.isEmpty()) {
            return stack.copy();
        }
        ItemResource resource = ItemResource.of(stack);
        try (Transaction transaction = Transaction.open(null)) {
            int inserted = ResourceHandlerUtil.insertStacking(handler, resource, stack.getCount(), transaction);
            if (!simulate) {
                transaction.commit();
            }
            int remaining = stack.getCount() - inserted;
            return remaining <= 0 ? ItemStack.EMPTY : stack.copyWithCount(remaining);
        }
    }
}
