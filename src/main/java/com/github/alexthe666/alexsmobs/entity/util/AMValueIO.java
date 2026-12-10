package com.github.alexthe666.alexsmobs.entity.util;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * 26.4 replaced compound-tag entity serialization with {@link ValueInput}/{@link ValueOutput}.
 * Several Alex's Mobs features (bucket tags, swallowed entities, anthills) still carry plain
 * {@link CompoundTag}s in item/block data, so these helpers bridge the two worlds.
 */
public final class AMValueIO {

    private AMValueIO() {
    }

    public static ValueOutput output() {
        return TagValueOutput.createWithoutContext(ProblemReporter.DISCARDING);
    }

    public static CompoundTag toTag(ValueOutput output) {
        if (output instanceof TagValueOutput tagOutput) {
            return tagOutput.buildResult();
        }
        throw new IllegalArgumentException("Not a tag-backed output: " + output);
    }

    public static ValueInput input(CompoundTag tag, Level level) {
        return TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), tag);
    }

    /**
     * 26.4 removed {@code ItemStack.parseOptional}; this keeps the old call shape for stored stacks.
     */
    public static net.minecraft.world.item.ItemStack parseItem(net.minecraft.core.HolderLookup.Provider registries, CompoundTag tag) {
        return net.minecraft.world.item.ItemStack.CODEC
                .parse(registries.createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE), tag)
                .result()
                .orElse(net.minecraft.world.item.ItemStack.EMPTY);
    }

    /**
     * 26.4 removed {@code ItemStack#save}/{@code saveOptional}; encode with the item codec instead.
     */
    public static CompoundTag saveItem(net.minecraft.core.HolderLookup.Provider registries, net.minecraft.world.item.ItemStack stack) {
        return net.minecraft.world.item.ItemStack.CODEC
                .encodeStart(registries.createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE), stack)
                .result().map(t -> (CompoundTag) t).orElseGet(CompoundTag::new);
    }

    /**
     * 26.4 removed {@code CompoundTag#getUUID}; ids are stored as int arrays now.
     */
    public static java.util.UUID getUuid(CompoundTag tag, String name) {
        return tag.getIntArray(name).map(net.minecraft.core.UUIDUtil::uuidFromIntArray).orElse(null);
    }

    /**
     * Reads the whole backing tag so legacy compound-based entity code can keep working unchanged.
     */
    public static CompoundTag toCompound(ValueInput input) {
        return input.read(com.mojang.serialization.MapCodec.assumeMapUnsafe(CompoundTag.CODEC)).orElseGet(CompoundTag::new);
    }

    /**
     * 26.4 removed {@code NbtUtils#writeBlockPos}/{@code readBlockPos}; use the BlockPos codec.
     */
    public static CompoundTag writeBlockPos(net.minecraft.core.BlockPos pos) {
        return net.minecraft.core.BlockPos.CODEC
                .encodeStart(net.minecraft.nbt.NbtOps.INSTANCE, pos)
                .result().map(t -> (CompoundTag) t).orElseGet(CompoundTag::new);
    }

    public static net.minecraft.core.BlockPos readBlockPos(CompoundTag tag, String name) {
        return tag.getCompound(name)
                .flatMap(t -> net.minecraft.core.BlockPos.CODEC.parse(net.minecraft.nbt.NbtOps.INSTANCE, t).result())
                .orElse(net.minecraft.core.BlockPos.ZERO);
    }

    /**
     * Writes a legacy compound into a {@link ValueOutput}. Every vanilla/NeoForge save path is tag-backed.
     */
    public static void store(ValueOutput output, CompoundTag tag) {
        if (output instanceof TagValueOutput tagOutput) {
            tagOutput.store(tag);
        } else {
            throw new IllegalArgumentException("Not a tag-backed output: " + output);
        }
    }
}
