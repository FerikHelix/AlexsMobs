package com.github.alexthe666.alexsmobs.client.render.layer;

import com.github.alexthe666.alexsmobs.client.render.AMRenderLayer;

import net.minecraft.client.renderer.rendertype.RenderTypes;

import com.github.alexthe666.alexsmobs.client.model.ModelAnteater;
import com.github.alexthe666.alexsmobs.client.model.ModelLeafcutterAnt;
import com.github.alexthe666.alexsmobs.client.render.RenderAnteater;
import com.github.alexthe666.alexsmobs.entity.EntityAnteater;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import com.github.alexthe666.alexsmobs.client.render.AMBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class LayerAnteaterTongueItem extends AMRenderLayer<EntityAnteater, ModelAnteater> {

    private static final Identifier TEXTURE = Identifier.parse("alexsmobs:textures/entity/leafcutter_ant.png");
    private final ModelLeafcutterAnt ANT_MODEL = new ModelLeafcutterAnt();

    public LayerAnteaterTongueItem(RenderAnteater render) {
        super(render);
    }

    public void render(PoseStack matrixStackIn, AMBufferSource bufferIn, int packedLightIn, EntityAnteater anteater, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        ItemStack itemstack = anteater.getMainHandItem();
        if(!itemstack.isEmpty() || anteater.hasAntOnTongue()){
            double tongueM = Math.min(Math.sin(ageInTicks * 0.15F), 0);
            float scaleItem = -0.2F * (float) tongueM * (anteater.prevTongueProgress + (anteater.tongueProgress - anteater.prevTongueProgress) * partialTicks * 0.2F);

            matrixStackIn.pushPose();
            if(anteater.isBaby()){
                matrixStackIn.scale(0.35F, 0.35F, 0.35F);
                matrixStackIn.translate(0.0D, 2.8D, 0D);
            }
            matrixStackIn.pushPose();
            translateToTongue(matrixStackIn);
            if(anteater.isBaby()){
                matrixStackIn.translate(0.0D, 0.2F, -0.22D);
            }
            matrixStackIn.translate(-0.0, 0.0F, -0.35F);
            matrixStackIn.scale(scaleItem, scaleItem, scaleItem);
            if(anteater.hasAntOnTongue()){
                matrixStackIn.pushPose();
                matrixStackIn.translate(0F, -1.35F, -0.01F);
                VertexConsumer ivertexbuilder = bufferIn.getBuffer(RenderTypes.entityCutout(TEXTURE));
                ANT_MODEL.animateAnteater(anteater, partialTicks);
                ANT_MODEL.renderToBufferCustom(matrixStackIn, ivertexbuilder, packedLightIn, OverlayTexture.NO_OVERLAY, -1);
                matrixStackIn.popPose();

            }else{
                matrixStackIn.rotate(Axis.XP.rotationDegrees(90F));
                net.minecraft.client.renderer.item.ItemStackRenderState renderer = new net.minecraft.client.renderer.item.ItemStackRenderState();
                Minecraft.getInstance().getItemModelResolver().updateForLiving(renderer, itemstack, ItemDisplayContext.GROUND, anteater);
                renderer.submit(matrixStackIn, this.submitNodeCollector, packedLightIn, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, 0);
            }
            matrixStackIn.popPose();
            matrixStackIn.popPose();
        }
    }

    protected void translateToTongue(PoseStack matrixStack) {
        this.getParentModel().root.translateAndRotate(matrixStack);
        this.getParentModel().body.translateAndRotate(matrixStack);
        this.getParentModel().head.translateAndRotate(matrixStack);
        this.getParentModel().snout.translateAndRotate(matrixStack);
        this.getParentModel().tongue1.translateAndRotate(matrixStack);
        this.getParentModel().tongue2.translateAndRotate(matrixStack);
    }
}
