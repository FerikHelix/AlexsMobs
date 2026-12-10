package com.github.alexthe666.alexsmobs.client.render.layer;

import com.github.alexthe666.alexsmobs.client.render.AMRenderLayer;import com.github.alexthe666.alexsmobs.client.render.AMRenderUtil;

import net.minecraft.client.renderer.rendertype.RenderTypes;

import com.github.alexthe666.alexsmobs.client.model.ModelEndergrade;
import com.github.alexthe666.alexsmobs.client.render.RenderEndergrade;
import com.github.alexthe666.alexsmobs.entity.EntityEndergrade;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.github.alexthe666.alexsmobs.client.render.AMBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.Identifier;

public class LayerEndergradeSaddle extends AMRenderLayer<EntityEndergrade, ModelEndergrade> {
    private static final Identifier TEXTURE = Identifier.parse("alexsmobs:textures/entity/endergrade_saddle.png");

    public LayerEndergradeSaddle(RenderEndergrade renderGrizzlyBear) {
        super(renderGrizzlyBear);
    }

    public void render(PoseStack matrixStackIn, AMBufferSource bufferIn, int packedLightIn, EntityEndergrade entitylivingbaseIn, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        if(entitylivingbaseIn.isSaddled()){
            VertexConsumer ivertexbuilder = bufferIn.getBuffer(RenderTypes.entityCutout(TEXTURE));
            this.getParentModel().renderToBufferCustom(matrixStackIn, ivertexbuilder, packedLightIn, AMRenderUtil.getOverlayCoords(entitylivingbaseIn, 0.0F), -1);
        }
    }
}
