package com.github.alexthe666.alexsmobs.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

/**
 * Compatibility base for the 1.20.1 style block entity renderers.
 */
public abstract class AMBlockEntityRenderer<T extends BlockEntity>
        implements BlockEntityRenderer<T, AMBlockEntityState> {

    protected SubmitNodeCollector submitNodeCollector;

    @Override
    public AMBlockEntityState createRenderState() {
        return new AMBlockEntityState();
    }

    @Override
    public void extractRenderState(T blockEntity, AMBlockEntityState state, float partialTicks, Vec3 cameraPosition,
            ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        state.entity = blockEntity;
        state.partialTick = partialTicks;
    }

    @Override
    public void submit(AMBlockEntityState state, PoseStack poseStack, SubmitNodeCollector collector,
            CameraRenderState camera) {
        this.submitNodeCollector = collector;
        AMSubmitBufferSource buffer = new AMSubmitBufferSource(collector);
        this.render((T) state.entity, state.partialTick, poseStack, buffer, state.lightCoords, OverlayTexture.NO_OVERLAY);
        buffer.flush();
    }

    public void render(T blockEntity, float partialTicks, PoseStack poseStack, AMBufferSource buffer,
            int combinedLight, int combinedOverlay) {
    }
}
