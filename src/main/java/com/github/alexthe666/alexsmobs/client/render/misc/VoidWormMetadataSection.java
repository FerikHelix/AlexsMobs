package com.github.alexthe666.alexsmobs.client.render.misc;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.packs.metadata.MetadataSectionType;

public class VoidWormMetadataSection {
    private static final Codec<VoidWormMetadataSection> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.BOOL.fieldOf("end_portal_texture").forGetter(s -> s.hasEndPortalTexture)
    ).apply(i, VoidWormMetadataSection::new));
    public static final MetadataSectionType<VoidWormMetadataSection> SERIALIZER = new MetadataSectionType<>("void_worm", CODEC);
    private final boolean hasEndPortalTexture;

    public VoidWormMetadataSection(){
        this.hasEndPortalTexture = false;
    }

    public VoidWormMetadataSection(boolean hasEndPortalTexture) {
        this.hasEndPortalTexture = hasEndPortalTexture;
    }

    public boolean isEndPortalTexture() {
        return this.hasEndPortalTexture;
    }
}
