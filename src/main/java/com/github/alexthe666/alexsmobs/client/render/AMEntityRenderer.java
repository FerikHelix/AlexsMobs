package com.github.alexthe666.alexsmobs.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.Entity;

/**
 * Compatibility base for the 1.20.1 style projectile renderers. The legacy {@code render} body keeps
 * writing through an {@link AMBufferSource}; {@link AMSubmitBufferSource} replays it into the 26.4
 * submit pipeline.
 */
public abstract class AMEntityRenderer<T extends Entity> extends EntityRenderer<T, AMRenderState> {

    protected SubmitNodeCollector submitNodeCollector;

    public AMEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public AMRenderState createRenderState() {
        return new AMRenderState();
    }

    @Override
    public void extractRenderState(T entity, AMRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.entity = entity;
    }

    @Override
    public void submit(AMRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        this.submitNodeCollector = collector;
        AMSubmitBufferSource buffer = new AMSubmitBufferSource(collector);
        this.render((T) state.entity, state.bodyRot, state.partialTick, poseStack, buffer, state.lightCoords);
        buffer.flush();
        super.submit(state, poseStack, collector, camera);
    }

    public void render(T entity, float entityYaw, float partialTicks, PoseStack poseStack, AMBufferSource buffer,
            int packedLight) {
    }

    @Override
    public boolean shouldRender(T entity, Frustum frustum, double camX, double camY, double camZ, float partialTicks) {
        return this.shouldRender(entity, frustum, camX, camY, camZ);
    }

    public boolean shouldRender(T entity, Frustum frustum, double camX, double camY, double camZ) {
        return super.shouldRender(entity, frustum, camX, camY, camZ, 0.0F);
    }
}
