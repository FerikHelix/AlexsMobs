package com.github.alexthe666.alexsmobs.client.render;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.rendertype.RenderType;

/**
 * Minimal stand-in for the removed {@code AMBufferSource}. Implementations hand out a
 * {@link VertexConsumer} for a {@link RenderType}; {@link AMSubmitBufferSource} defers the actual
 * drawing into a {@link net.minecraft.client.renderer.SubmitNodeCollector}.
 */
public interface AMBufferSource {
    VertexConsumer getBuffer(RenderType renderType);
}
