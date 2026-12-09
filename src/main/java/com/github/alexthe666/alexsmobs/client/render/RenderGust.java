package com.github.alexthe666.alexsmobs.client.render;

import net.minecraft.client.renderer.rendertype.RenderTypes;

import com.github.alexthe666.alexsmobs.client.model.ModelGuster;
import com.github.alexthe666.alexsmobs.entity.EntityGust;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.github.alexthe666.alexsmobs.client.render.AMBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class RenderGust extends AMEntityRenderer<EntityGust> {
    private static final Identifier TEXTURE = Identifier.parse("alexsmobs:textures/entity/guster.png");
    private final ModelGuster model = new ModelGuster();

    public RenderGust(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn);
    }

    public void render(EntityGust entityIn, float entityYaw, float partialTicks, PoseStack matrixStackIn, AMBufferSource bufferIn, int packedLightIn) {
        matrixStackIn.pushPose();
        matrixStackIn.translate(0.0D, (double)0.5F, 0.0D);
        if(!entityIn.getVertical()){
            matrixStackIn.rotate(Axis.XP.rotationDegrees(180F));
        }else{
            matrixStackIn.rotate(Axis.XP.rotationDegrees(-180F));

        }
        matrixStackIn.rotate(Axis.YP.rotationDegrees(Mth.lerp(partialTicks, entityIn.yRotO, entityIn.getYRot()) - 90.0F));
        matrixStackIn.scale(0.5F, 0.5F, 0.5F);
        VertexConsumer ivertexbuilder = bufferIn.getBuffer(RenderTypes.entityTranslucent(TEXTURE));
        this.model.hideEyes();
        this.model.renderToBufferCustom(matrixStackIn, ivertexbuilder, packedLightIn, OverlayTexture.NO_OVERLAY, -1);
        this.model.animateGust(entityIn, 0, 0, entityIn.tickCount + partialTicks);
        this.model.showEyes();
        matrixStackIn.popPose();
        super.render(entityIn, entityYaw, partialTicks, matrixStackIn, bufferIn, packedLightIn);
    }

    public Identifier getTextureLocation(EntityGust entity) {
        return TEXTURE;
    }
}
