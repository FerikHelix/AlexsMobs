package com.github.alexthe666.alexsmobs.misc;

import com.github.alexthe666.alexsmobs.AlexsMobs;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.Optional;
import java.util.UUID;

/**
 * Custom entity data serializers. 26.4 requires modded serializers to be
 * registered to {@code NeoForgeRegistries.ENTITY_DATA_SERIALIZERS} (synced in
 * registration order) instead of being created ad hoc.
 */
public final class AMEntityDataSerializers {

    public static final DeferredRegister<EntityDataSerializer<?>> SERIALIZERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.ENTITY_DATA_SERIALIZERS, AlexsMobs.MODID);

    public static final DeferredHolder<EntityDataSerializer<?>, EntityDataSerializer<Optional<UUID>>> OPTIONAL_UUID =
            SERIALIZERS.register("optional_uuid",
                    () -> EntityDataSerializer.forValueType(ByteBufCodecs.optional(UUIDUtil.STREAM_CODEC)));

    public static final DeferredHolder<EntityDataSerializer<?>, EntityDataSerializer<CompoundTag>> COMPOUND_TAG =
            SERIALIZERS.register("compound_tag", () -> EntityDataSerializer.forValueType(StreamCodec.of(
                    (buf, tag) -> buf.writeNbt(tag),
                    buf -> {
                        CompoundTag read = buf.readNbt();
                        return read == null ? new CompoundTag() : read;
                    })));

    private AMEntityDataSerializers() {
    }
}
