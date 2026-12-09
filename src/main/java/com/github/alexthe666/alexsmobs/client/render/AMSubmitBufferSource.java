package com.github.alexthe666.alexsmobs.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Collects legacy render calls per render type and submits each buffer once at flush time.
 */
public final class AMSubmitBufferSource implements AMBufferSource {
    private final SubmitNodeCollector collector;
    private final Map<RenderType, AMRecordingVertexConsumer> buffers = new LinkedHashMap<>();

    public AMSubmitBufferSource(SubmitNodeCollector collector) {
        this.collector = collector;
    }

    @Override
    public VertexConsumer getBuffer(RenderType renderType) {
        return this.buffers.computeIfAbsent(renderType, type -> new AMRecordingVertexConsumer());
    }

    public void flush() {
        if (this.buffers.isEmpty()) {
            return;
        }
        this.buffers.forEach((renderType, recorder) -> {
            if (!recorder.isEmpty()) {
                this.collector.submitCustomGeometry(new PoseStack(), renderType, (pose, buffer) -> recorder.replay(buffer));
            }
        });
        this.buffers.clear();
    }
}
