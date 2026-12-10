package com.github.alexthe666.alexsmobs.client.render.layer;

import com.github.alexthe666.alexsmobs.client.render.AMRenderLayer;
import com.github.alexthe666.alexsmobs.client.render.AMRenderUtil;
import com.github.alexthe666.alexsmobs.client.render.AMRenderState;

import net.minecraft.client.renderer.rendertype.RenderTypes;

import com.github.alexthe666.alexsmobs.client.model.ModelVoidWormBody;
import com.github.alexthe666.alexsmobs.client.model.ModelVoidWormTail;
import com.github.alexthe666.alexsmobs.client.render.AMColorUtil;
import com.github.alexthe666.alexsmobs.client.render.AMRenderTypes;
import com.github.alexthe666.alexsmobs.client.render.misc.VoidWormMetadataSection;
import com.github.alexthe666.alexsmobs.entity.EntityVoidWormPart;
import com.github.alexthe666.citadel.client.model.AdvancedEntityModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.unimi.dsi.fastutil.objects.Object2BooleanMap;
import it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap;
import com.github.alexthe666.alexsmobs.client.render.AMBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.LivingEntity;

public abstract class LayerVoidWormGlow<T extends LivingEntity, M extends AdvancedEntityModel<AMRenderState>> extends AMRenderLayer<T, M> {

    private final ResourceManager resourceManager;
    private final Object2BooleanMap<Identifier> mcmetaData;
    private AdvancedEntityModel<AMRenderState> layerModel;
    private final AdvancedEntityModel<AMRenderState> bodyModel = new ModelVoidWormBody(1.001F);
    private final AdvancedEntityModel<AMRenderState> tailModel = new ModelVoidWormTail(1.001F);

    public LayerVoidWormGlow(RenderLayerParent<AMRenderState, M> renderer, ResourceManager resourceManager,
            AdvancedEntityModel<AMRenderState> layerModel) {
        super(renderer);
        this.resourceManager = resourceManager;
        this.mcmetaData = new Object2BooleanOpenHashMap<>();
        this.layerModel = layerModel;
    }

    @Override
    public void render(PoseStack matrixStackIn, AMBufferSource bufferIn, int packedLightIn, T worm, float limbSwing,
            float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        Identifier texture = getGlowTexture(worm);
        boolean special = isSpecialRenderer(texture);

        if (isGlowing(worm) || special) {
            if (special) {
                if (worm instanceof EntityVoidWormPart body) {
                    this.layerModel = body.isTail() ? tailModel : bodyModel;
                }
                this.layerModel.setupAnim(this.renderState);
                VertexConsumer consumer = AMRenderTypes.createMergedVertexConsumer(bufferIn.getBuffer(AMRenderTypes.VOID_WORM_PORTAL_OVERLAY), bufferIn.getBuffer(RenderTypes.entityCutout(texture)));
                this.layerModel.renderToBufferCustom(matrixStackIn, consumer, 240, OverlayTexture.NO_OVERLAY, -1);
            } else {
                float f = getAlpha(worm);
                this.getParentModel().renderToBufferCustom(matrixStackIn, bufferIn.getBuffer(RenderTypes.eyes(texture)), 240,
                        AMRenderUtil.getOverlayCoords(worm, 1.0F), AMColorUtil.packColor(1.0F, 1.0F, 1.0F, f));
            }
        }
    }

    public abstract Identifier getGlowTexture(LivingEntity worm);

    public abstract boolean isGlowing(LivingEntity livingEntity);

    public abstract float getAlpha(LivingEntity livingEntity);

    private boolean isSpecialRenderer(Identifier resourceLocation) {
        if (mcmetaData.containsKey(resourceLocation)) {
            return mcmetaData.get(resourceLocation);
        }
        if (this.resourceManager.getResource(resourceLocation).isPresent()) {
            Resource resource = this.resourceManager.getResource(resourceLocation).get();
            try {
                VoidWormMetadataSection section = resource.metadata().getSection(VoidWormMetadataSection.SERIALIZER)
                        .orElse(new VoidWormMetadataSection());
                mcmetaData.put(resourceLocation, section.isEndPortalTexture());
                return section.isEndPortalTexture();
            } catch (Exception e) {
                e.printStackTrace();
                mcmetaData.put(resourceLocation, false);
                return false;
            }
        }
        mcmetaData.put(resourceLocation, false);
        return false;
    }

}
