package com.github.alexthe666.alexsmobs.client.render.layer;

import com.github.alexthe666.alexsmobs.client.render.AMRenderLayer;import com.github.alexthe666.alexsmobs.client.render.AMRenderUtil;

import net.minecraft.client.renderer.rendertype.RenderTypes;

import com.github.alexthe666.alexsmobs.client.model.ModelCockroach;
import com.github.alexthe666.alexsmobs.client.model.layered.AMModelLayers;
import com.github.alexthe666.alexsmobs.client.model.layered.ModelSombrero;
import com.github.alexthe666.alexsmobs.client.render.RenderCockroach;
import com.github.alexthe666.alexsmobs.entity.EntityCockroach;
import com.github.alexthe666.alexsmobs.item.AMItemRegistry;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import com.github.alexthe666.alexsmobs.client.render.AMBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class LayerCockroachMaracas extends AMRenderLayer<EntityCockroach, ModelCockroach> {

    private ItemStack stack;
    private final EntityRendererProvider.Context context;
    private ModelSombrero sombrero;
    private static final Identifier SOMBRERO_TEX = Identifier.parse("alexsmobs:textures/armor/sombrero.png");

    public LayerCockroachMaracas(RenderCockroach render, EntityRendererProvider.Context renderManagerIn) {
        super(render);
        this.context = renderManagerIn;
        // Do not bakeLayer() or create ItemStacks here: entity renderers are
        // instantiated during dispatcher creation at startup, before baked
        // model layers and item components exist. Doing either in the
        // constructor corrupted renderer dispatch (black frames, caught as
        // "Failed to create model for alexsmobs:cockroach"). Create both
        // lazily on first render instead.
    }

    private ItemStack stack() {
        if (this.stack == null) {
            this.stack = new ItemStack(AMItemRegistry.MARACA.get());
        }
        return this.stack;
    }

    private ModelSombrero sombrero() {
        if (this.sombrero == null) {
            this.sombrero = new ModelSombrero(this.context.bakeLayer(AMModelLayers.SOMBRERO));
        }
        return this.sombrero;
    }

    public void render(PoseStack matrixStackIn, AMBufferSource bufferIn, int packedLightIn, EntityCockroach entitylivingbaseIn, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        if(entitylivingbaseIn.hasMaracas()){
            net.minecraft.client.renderer.item.ItemStackRenderState renderer = new net.minecraft.client.renderer.item.ItemStackRenderState();
            matrixStackIn.pushPose();
            if (entitylivingbaseIn.isBaby()) {
                matrixStackIn.scale(0.65F, 0.65F, 0.65F);
                matrixStackIn.translate(0.0D, 0.815D, 0.125D);
            }
            matrixStackIn.pushPose();
            translateToHand(0, matrixStackIn);
            matrixStackIn.translate(-0.25F, 0.0F, 0);
            matrixStackIn.scale(1.4F, 1.4F, 1.4F);
            matrixStackIn.rotate(Axis.XP.rotationDegrees(-90F));
            matrixStackIn.rotate(Axis.ZP.rotationDegrees(60F));
            Minecraft.getInstance().getItemModelResolver().updateForLiving(renderer, stack(), ItemDisplayContext.GROUND, entitylivingbaseIn);
                renderer.submit(matrixStackIn, this.submitNodeCollector, packedLightIn, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, 0);
            matrixStackIn.popPose();
            matrixStackIn.pushPose();
            translateToHand(1, matrixStackIn);
            matrixStackIn.translate(0.25F, 0.0F, 0);
            matrixStackIn.scale(1.4F, 1.4F, 1.4F);
            matrixStackIn.rotate(Axis.XP.rotationDegrees(90F));
            matrixStackIn.rotate(Axis.ZP.rotationDegrees(-120F));
            Minecraft.getInstance().getItemModelResolver().updateForLiving(renderer, stack(), ItemDisplayContext.GROUND, entitylivingbaseIn);
                renderer.submit(matrixStackIn, this.submitNodeCollector, packedLightIn, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, 0);
            matrixStackIn.popPose();
            matrixStackIn.pushPose();
            translateToHand(2, matrixStackIn);
            matrixStackIn.translate(-0.35F, 0.0F, 0);
            matrixStackIn.scale(1.4F, 1.4F, 1.4F);
            matrixStackIn.rotate(Axis.XP.rotationDegrees(-90F));
            matrixStackIn.rotate(Axis.ZP.rotationDegrees(60F));
            Minecraft.getInstance().getItemModelResolver().updateForLiving(renderer, stack(), ItemDisplayContext.GROUND, entitylivingbaseIn);
                renderer.submit(matrixStackIn, this.submitNodeCollector, packedLightIn, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, 0);
            matrixStackIn.popPose();
            matrixStackIn.pushPose();
            translateToHand(3, matrixStackIn);
            matrixStackIn.translate(0.35F, 0.0F, 0);
            matrixStackIn.scale(1.4F, 1.4F, 1.4F);
            matrixStackIn.rotate(Axis.XP.rotationDegrees(90F));
            matrixStackIn.rotate(Axis.ZP.rotationDegrees(-120F));
            Minecraft.getInstance().getItemModelResolver().updateForLiving(renderer, stack(), ItemDisplayContext.GROUND, entitylivingbaseIn);
                renderer.submit(matrixStackIn, this.submitNodeCollector, packedLightIn, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, 0);
            matrixStackIn.popPose();
            if(!entitylivingbaseIn.isHeadless()){
                matrixStackIn.pushPose();
                translateToHand(4, matrixStackIn);
                matrixStackIn.translate(0F, -0.4F, -0.01F);
                matrixStackIn.translate(0F, entitylivingbaseIn.danceProgress * 0.045F, entitylivingbaseIn.danceProgress * -0.09F);
                matrixStackIn.scale(0.8F, 0.8F, 0.8F);
                matrixStackIn.rotate(Axis.XP.rotationDegrees(60F * entitylivingbaseIn.danceProgress * 0.2F));
                VertexConsumer ivertexbuilder = bufferIn.getBuffer(RenderTypes.entityCutout(SOMBRERO_TEX));
                sombrero().renderToBuffer(matrixStackIn, ivertexbuilder, packedLightIn, AMRenderUtil.getOverlayCoords(entitylivingbaseIn, 0.0F), -1);
                matrixStackIn.popPose();
            }
            matrixStackIn.popPose();
        }
    }

    protected void translateToHand(int hand, PoseStack matrixStack) {
        this.getParentModel().root.translateAndRotate(matrixStack);
        this.getParentModel().abdomen.translateAndRotate(matrixStack);
        if (hand == 0) {
            this.getParentModel().right_leg_front.translateAndRotate(matrixStack);
        } else if (hand == 1) {
            this.getParentModel().left_leg_front.translateAndRotate(matrixStack);
        } else if (hand == 2) {
            this.getParentModel().right_leg_mid.translateAndRotate(matrixStack);
        } else if (hand == 3) {
            this.getParentModel().left_leg_mid.translateAndRotate(matrixStack);
        }else{
            this.getParentModel().neck.translateAndRotate(matrixStack);
            this.getParentModel().head.translateAndRotate(matrixStack);
        }
    }
}
