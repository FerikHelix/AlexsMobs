package com.github.alexthe666.alexsmobs.misc;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.UseRemainder;

/**
 * 26.4 replaced the crafting-remainder item methods with the {@code minecraft:use_remainder} component.
 */
public final class AMItemUtil {

    private AMItemUtil() {
    }

    public static ItemStack craftingRemainder(ItemStack stack) {
        UseRemainder remainder = stack.get(DataComponents.USE_REMAINDER);
        return remainder == null ? ItemStack.EMPTY : remainder.convertInto().create();
    }
}
