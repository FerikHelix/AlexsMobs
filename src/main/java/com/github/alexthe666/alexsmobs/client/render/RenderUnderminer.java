package com.github.alexthe666.alexsmobs.client.render;

import com.github.alexthe666.alexsmobs.client.model.ModelUnderminerDwarf;
import com.github.alexthe666.alexsmobs.client.model.layered.AMModelLayers;
import com.github.alexthe666.alexsmobs.client.render.layer.LayerUnderminerItem;
import com.github.alexthe666.alexsmobs.entity.EntityUnderminer;
import com.github.alexthe666.citadel.client.model.AdvancedEntityModel;
import com.github.alexthe666.citadel.client.model.AdvancedModelBox;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class RenderUnderminer extends AMMobRenderer<EntityUnderminer, AdvancedEntityModel<AMRenderState>> {
    private static final Identifier TEXTURE_DWARF = Identifier
            .parse("alexsmobs:textures/entity/underminer_dwarf.png");
    private static final Identifier TEXTURE_0 = Identifier
            .parse("alexsmobs:textures/entity/underminer_0.png");
    private static final Identifier TEXTURE_1 = Identifier
            .parse("alexsmobs:textures/entity/underminer_1.png");
    public static final List<Identifier> BREAKING_LOCATIONS = IntStream.range(0, 10)
            .mapToObj((destroyStage) -> Identifier
                    .parse("alexsmobs:textures/block/ghostly_pickaxe/destroy_stage_" + destroyStage + ".png"))
            .collect(Collectors.toList());
    private static final ModelUnderminerDwarf DWARF_MODEL = new ModelUnderminerDwarf();
    private static AdvancedEntityModel<AMRenderState> NORMAL_MODEL = null;
    private static final List<RenderType> DESTROY_TYPES = BREAKING_LOCATIONS.stream()
            .map(AMRenderTypes::getGhostCrumbling).collect(Collectors.toList());
    public static boolean renderWithPickaxe = false;

    public RenderUnderminer(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, DWARF_MODEL, 0.4F);
        NORMAL_MODEL = new HumanoidWrapper(new HumanoidModel<>(
                Minecraft.getInstance().getEntityModels().bakeLayer(AMModelLayers.UNDERMINER)));
        this.addLayer(new LayerUnderminerItem(this));
    }

    @Override
    public void extractRenderState(EntityUnderminer entity, AMRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        this.model = entity.isDwarf() ? DWARF_MODEL : NORMAL_MODEL;
        state.shadowRadius = 0.9F * alpha(entity, partialTicks);
    }

    @Override
    protected int getModelTint(AMRenderState state) {
        EntityUnderminer entity = (EntityUnderminer) state.entity;
        boolean hurt = Math.max(entity.hurtTime, entity.deathTime) > 0;
        return AMColorUtil.packColor(hurt ? 0.4F : 1.0F, hurt ? 0.8F : 1.0F, hurt ? 0.7F : 1.0F,
                alpha(entity, state.partialTick));
    }

    @Override
    protected RenderType getRenderType(AMRenderState state, boolean isBodyVisible, boolean forceTransparent,
            boolean appearGlowing) {
        EntityUnderminer entity = (EntityUnderminer) state.entity;
        if (entity.isFullyHidden()) {
            return null;
        }
        Identifier resourcelocation = this.getTextureLocation(entity);
        return appearGlowing ? RenderTypes.outline(resourcelocation) : AMRenderTypes.getUnderminer(resourcelocation);
    }

    @Override
    protected void scale(AMRenderState state, PoseStack matrixStackIn) {
        matrixStackIn.scale(0.925F, 0.925F, 0.925F);
    }

    private static float alpha(EntityUnderminer entity, float partialTicks) {
        float hide = (entity.prevHidingProgress
                + (entity.hidingProgress - entity.prevHidingProgress) * partialTicks) * 0.1F;
        return (1F - hide) * 0.6F;
    }

    public boolean shouldRender(EntityUnderminer livingEntityIn, Frustum camera, double camX, double camY,
            double camZ) {
        if (super.shouldRender(livingEntityIn, camera, camX, camY, camZ)) {
            return true;
        } else {
            if (livingEntityIn.getMiningPos() != null) {
                BlockPos pos = livingEntityIn.getMiningPos();
                if (pos != null) {
                    Vec3 vector3d = Vec3.atLowerCornerOf(pos);
                    Vec3 vector3dCorner = Vec3.atLowerCornerOf(pos).add(1, 1, 1);
                    return camera.isVisible(new AABB(vector3d.x, vector3d.y, vector3d.z, vector3dCorner.x,
                            vector3dCorner.y, vector3dCorner.z));
                }
            }
            return false;
        }
    }

    @Override
    public void render(EntityUnderminer entityIn, float entityYaw, float partialTicks, PoseStack matrixStackIn,
            AMBufferSource bufferIn, int packedLightIn) {
        // 26.4 removed BlockRenderer#renderBreakingTexture and the model-data manager, so the
        // mining crack overlay has no direct equivalent yet; DESTROY_TYPES above are kept for
        // when a custom crack pass is reimplemented.
    }

    public Identifier getTextureLocation(EntityUnderminer entity) {
        return entity.isDwarf() ? TEXTURE_DWARF : entity.getVariant() == 0 ? TEXTURE_0 : TEXTURE_1;
    }

    /** Bridges the vanilla humanoid model behind Citadel's AdvancedEntityModel API. */
    static class HumanoidWrapper extends AdvancedEntityModel<AMRenderState> implements ArmedModel<AMRenderState> {
        private final HumanoidModel<AMRenderState> inner;

        HumanoidWrapper(HumanoidModel<AMRenderState> inner) {
            this.inner = inner;
        }

        @Override
        public void setupAnim(AMRenderState state) {
            this.inner.setupAnim(state);
        }

        @Override
        public Iterable<com.github.alexthe666.citadel.client.model.basic.BasicModelPart> parts() {
            return List.of();
        }

        @Override
        public Iterable<AdvancedModelBox> getAllParts() {
            return List.of();
        }

        @Override
        public void renderToBufferCustom(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLightIn,
                int packedOverlayIn, int color) {
            this.inner.renderToBuffer(poseStack, vertexConsumer, packedLightIn, packedOverlayIn, color);
        }

        @Override
        public void translateToHand(AMRenderState state, HumanoidArm arm, PoseStack poseStack) {
            this.inner.translateToHand(state, arm, poseStack);
        }
    }
}
