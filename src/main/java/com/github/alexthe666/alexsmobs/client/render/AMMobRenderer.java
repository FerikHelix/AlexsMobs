package com.github.alexthe666.alexsmobs.client.render;

import com.github.alexthe666.citadel.client.model.AdvancedEntityModel;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.Mob;

/**
 * Compatibility base for the 1.20.1 style Alex's Mobs renderers.
 * <p>
 * 26.4 split rendering into {@code extractRenderState} and deferred {@code submit} phases and removed
 * {@code AMBufferSource}. This base extracts the live entity into {@link AMRenderState}, performs
 * the vanilla transform stack, renders the model through Citadel's {@code renderToBufferCustom}, and
 * forwards every buffer request to {@link AMSubmitBufferSource}. Subclasses keep their original
 * {@code render(entity, yaw, partialTick, poseStack, buffer, light)} overrides for extra passes.
 */
public abstract class AMMobRenderer<T extends Mob, M extends AdvancedEntityModel<AMRenderState>>
        extends MobRenderer<T, AMRenderState, M> {

    protected SubmitNodeCollector submitNodeCollector;

    public AMMobRenderer(EntityRendererProvider.Context context, M model, float shadow) {
        super(context, model, shadow);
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
        AMSubmitBufferSource modelBuffer = new AMSubmitBufferSource(collector);
        this.submitModel(state, poseStack, modelBuffer, state.lightCoords);
        modelBuffer.flush();

        if (this.shouldRenderLayers(state) && !this.layers.isEmpty()) {
            this.model.setupAnim(state);
            poseStack.pushPose();
            float layerScale = state.scale;
            poseStack.scale(layerScale, layerScale, layerScale);
            this.setupRotations(state, poseStack, state.bodyRot, layerScale);
            poseStack.scale(-1.0F, -1.0F, 1.0F);
            this.scale(state, poseStack);
            poseStack.translate(0.0F, -1.501F, 0.0F);
            for (RenderLayer<AMRenderState, M> layer : this.layers) {
                layer.submit(poseStack, collector, state.lightCoords, state, state.yRot, state.xRot);
            }
            poseStack.popPose();
        }

        AMSubmitBufferSource extraBuffer = new AMSubmitBufferSource(collector);
        this.render((T) state.entity, state.bodyRot, state.partialTick, poseStack, extraBuffer, state.lightCoords);
        extraBuffer.flush();

        if (state.leashStates != null) {
            for (EntityRenderState.LeashState leashState : state.leashStates) {
                collector.submitLeash(poseStack, leashState);
            }
        }
        this.submitNameDisplay(state, poseStack, collector, camera);
    }

    protected void submitModel(AMRenderState state, PoseStack poseStack, AMBufferSource buffer, int light) {
        poseStack.pushPose();
        float scale = state.scale;
        poseStack.scale(scale, scale, scale);
        this.setupRotations(state, poseStack, state.bodyRot, scale);
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        this.scale(state, poseStack);
        poseStack.translate(0.0F, -1.501F, 0.0F);
        boolean isBodyVisible = this.isBodyVisible(state);
        boolean forceTransparent = !isBodyVisible && !state.isInvisibleToPlayer;
        RenderType renderType = this.getRenderType(state, isBodyVisible, forceTransparent, state.appearsGlowing());
        if (renderType != null) {
            int overlay = getOverlayCoords(state, this.getWhiteOverlayProgress(state));
            int baseColor = forceTransparent ? 654311423 : -1;
            int tintedColor = ARGB.multiply(baseColor, this.getModelTint(state));
            this.model.young = state.isBaby;
            this.model.setupAnim(state);
            this.model.renderToBufferCustom(poseStack, buffer.getBuffer(renderType), light, overlay, tintedColor);
        }
        poseStack.popPose();
    }

    public void render(T entity, float entityYaw, float partialTicks, PoseStack poseStack, AMBufferSource buffer,
            int packedLight) {
    }

    /**
     * Legacy 1.20-style scale hook. Subclasses that still override
     * {@code scale(entity, poseStack, partialTicks)} keep working through this adapter;
     * subclasses overriding the 26.4 {@code scale(state, poseStack)} bypass it.
     */
    @Override
    protected void scale(AMRenderState state, PoseStack poseStack) {
        this.scale((T) state.entity, poseStack, state.partialTick);
    }

    protected void scale(T entity, PoseStack poseStack, float partialTicks) {
    }

    @Override
    protected RenderType getRenderType(AMRenderState state, boolean isBodyVisible, boolean forceTransparent,
            boolean appearGlowing) {
        return this.getRenderType((T) state.entity, isBodyVisible, forceTransparent, appearGlowing);
    }

    /** Legacy 1.20-style render-type hook mirroring the vanilla default. */
    protected RenderType getRenderType(T entity, boolean isBodyVisible, boolean forceTransparent,
            boolean appearGlowing) {
        Identifier texture = this.getTextureLocation(entity);
        if (forceTransparent) {
            return RenderTypes.entityTranslucentCull(texture);
        } else if (isBodyVisible) {
            return this.model.renderType(texture);
        } else {
            return appearGlowing ? RenderTypes.outline(texture) : null;
        }
    }

    @Override
    public Identifier getTextureLocation(AMRenderState state) {
        return this.getTextureLocation((T) state.entity);
    }

    public abstract Identifier getTextureLocation(T entity);

    @Override
    public boolean shouldRender(T entity, Frustum frustum, double camX, double camY, double camZ, float partialTicks) {
        return this.shouldRender(entity, frustum, camX, camY, camZ);
    }

    public boolean shouldRender(T entity, Frustum frustum, double camX, double camY, double camZ) {
        return super.shouldRender(entity, frustum, camX, camY, camZ, 0.0F);
    }
}
