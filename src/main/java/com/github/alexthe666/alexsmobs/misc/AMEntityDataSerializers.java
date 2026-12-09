package com.github.alexthe666.alexsmobs.misc;

import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.syncher.EntityDataSerializer;

import java.util.Optional;
import java.util.UUID;

/**
 * 26.4 dropped {@code AMEntityDataSerializers.OPTIONAL_UUID}; several Alex's Mobs entities still sync
 * optional owner/child ids, so the serializer is rebuilt here from the vanilla UUID stream codec.
 */
public final class AMEntityDataSerializers {

    public static final EntityDataSerializer<Optional<UUID>> OPTIONAL_UUID =
            EntityDataSerializer.forValueType(ByteBufCodecs.optional(UUIDUtil.STREAM_CODEC));

    private AMEntityDataSerializers() {
    }
}
