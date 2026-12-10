package com.github.alexthe666.alexsmobs.client.render.layer;

import com.github.alexthe666.alexsmobs.client.render.AMRenderLayer;

import net.minecraft.client.renderer.rendertype.RenderTypes;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import com.github.alexthe666.alexsmobs.client.render.AMBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;

public class LayerBasicGlow<T extends LivingEntity, M extends com.github.alexthe666.citadel.client.model.AdvancedEntityModel<com.github.alexthe666.alexsmobs.client.render.AMRenderState>> extends AMRenderLayer<T, M> {
    private final Identifier texture;
    private final RenderType renderType;

    public LayerBasicGlow(RenderLayerParent<com.github.alexthe666.alexsmobs.client.render.AMRenderState, M> renderer, Identifier texture) {
        super(renderer);
        this.texture = texture;
        this.renderType = RenderTypes.eyes(texture);
    }

    public boolean shouldCombineTextures() {
        return true;
    }

    @Override
    public void render(PoseStack matrixStackIn, AMBufferSource bufferIn, int packedLightIn, T entitylivingbaseIn, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        VertexConsumer ivertexbuilder = bufferIn.getBuffer(renderType);
        this.getParentModel().renderToBufferCustom(matrixStackIn, ivertexbuilder, packedLightIn, OverlayTexture.NO_OVERLAY, -1);

    }

}
