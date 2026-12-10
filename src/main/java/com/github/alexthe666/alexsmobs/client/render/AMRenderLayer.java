package com.github.alexthe666.alexsmobs.client.render;

import com.github.alexthe666.citadel.client.model.AdvancedEntityModel;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Compatibility base for the 1.20.1 style Alex's Mobs render layers. The state carries the live
 * entity, so the legacy {@code render(...)} body can be replayed against an {@link AMBufferSource}.
 */
public abstract class AMRenderLayer<T extends LivingEntity, M extends AdvancedEntityModel<AMRenderState>>
        extends RenderLayer<AMRenderState, M> {

    private final RenderLayerParent<AMRenderState, M> parent;
    protected SubmitNodeCollector submitNodeCollector;
    protected AMRenderState renderState;

    public AMRenderLayer(RenderLayerParent<AMRenderState, M> parent) {
        super(parent);
        this.parent = parent;
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, AMRenderState state,
            float yRot, float xRot) {
        this.submitNodeCollector = collector;
        this.renderState = state;
        AMSubmitBufferSource buffer = new AMSubmitBufferSource(collector);
        this.getParentModel().young = state.isBaby;
        this.getParentModel().setupAnim(state);
        this.render(poseStack, buffer, lightCoords, (T) state.entity, state.walkAnimationPos,
                state.walkAnimationSpeed, state.partialTick, state.ageInTicks, state.yRot, state.xRot);
        buffer.flush();
    }

    public abstract void render(PoseStack poseStack, AMBufferSource buffer, int packedLight, T entity,
            float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw,
            float headPitch);

    /** 26.4 replacement for the removed {@code ItemRenderer#renderStatic}. */
    protected void renderItemStack(ItemStack stack, ItemDisplayContext context, int lightCoords, int overlayCoords,
            PoseStack poseStack, Level level, int seed) {
        ItemStackRenderState state = new ItemStackRenderState();
        Minecraft.getInstance().getItemModelResolver().updateForTopItem(state, stack, context, level, null, seed);
        state.submit(poseStack, this.submitNodeCollector, lightCoords, overlayCoords, 0);
    }
}
