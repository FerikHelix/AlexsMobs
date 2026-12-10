package com.github.alexthe666.alexsmobs.client.render.layer;
import com.github.alexthe666.alexsmobs.client.render.AMRenderState;

import com.github.alexthe666.alexsmobs.client.render.AMRenderLayer;import com.github.alexthe666.alexsmobs.client.render.AMRenderUtil;

import net.minecraft.client.renderer.rendertype.RenderTypes;

import com.github.alexthe666.alexsmobs.client.render.RenderCentipedeHead;
import com.github.alexthe666.alexsmobs.entity.EntityCentipedeHead;
import com.github.alexthe666.citadel.client.model.AdvancedEntityModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.github.alexthe666.alexsmobs.client.render.AMBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.Identifier;

public class LayerCentipedeHeadEyes extends AMRenderLayer<EntityCentipedeHead, AdvancedEntityModel<AMRenderState>> {
    private static final Identifier TEXTURE = Identifier.parse("alexsmobs:textures/entity/cave_centipede_eyes.png");

    public LayerCentipedeHeadEyes(RenderCentipedeHead render) {
        super(render);
    }

    public void render(PoseStack matrixStackIn, AMBufferSource bufferIn, int packedLightIn, EntityCentipedeHead entitylivingbaseIn, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        VertexConsumer ivertexbuilder = bufferIn.getBuffer(RenderTypes.eyes(TEXTURE));
        this.getParentModel().renderToBufferCustom(matrixStackIn, ivertexbuilder, packedLightIn, AMRenderUtil.getOverlayCoords(entitylivingbaseIn, 0.0F), -1);

    }
}
