package com.github.alexthe666.alexsmobs.client.render;

import com.github.alexthe666.alexsmobs.client.render.AMRenderLayer;

import net.minecraft.client.renderer.rendertype.RenderTypes;

import com.github.alexthe666.alexsmobs.client.model.ModelToucan;
import com.github.alexthe666.alexsmobs.entity.EntityToucan;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import com.github.alexthe666.alexsmobs.client.render.AMBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class RenderToucan extends AMMobRenderer<EntityToucan, ModelToucan> {
    private static final Identifier TEXTURE_0 = Identifier.parse("alexsmobs:textures/entity/toucan/toucan_0.png");
    private static final Identifier TEXTURE_1 = Identifier.parse("alexsmobs:textures/entity/toucan/toucan_1.png");
    private static final Identifier TEXTURE_2 = Identifier.parse("alexsmobs:textures/entity/toucan/toucan_2.png");
    private static final Identifier TEXTURE_3 = Identifier.parse("alexsmobs:textures/entity/toucan/toucan_3.png");
    private static final Identifier TEXTURE_GOLDEN = Identifier.parse("alexsmobs:textures/entity/toucan/toucan_gold.png");
    private static final Identifier TEXTURE_SAM = Identifier.parse("alexsmobs:textures/entity/toucan/toucan_sam.png");

    public RenderToucan(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new ModelToucan(), 0.2F);
        this.addLayer(new LayerGlint(this));
        this.addLayer(new LayerHeldItem(this));
    }

    protected void scale(EntityToucan entitylivingbaseIn, PoseStack matrixStackIn, float partialTickTime) {
        matrixStackIn.scale(0.9F, 0.9F, 0.9F);
    }

    public Identifier getTextureLocation(EntityToucan entity) {
        if(entity.isSam()){
            return TEXTURE_SAM;
        }
        if(entity.isGolden()){
            return TEXTURE_GOLDEN;
        }
        switch (entity.getVariant()){
            case 3:
                return TEXTURE_3;
            case 2:
                return TEXTURE_2;
            case 1:
                return TEXTURE_1;
            default:
                return TEXTURE_0;
        }
    }

    static class LayerGlint extends AMRenderLayer<EntityToucan, ModelToucan> {

        public LayerGlint(RenderToucan render) {
            super(render);
        }

        public void render(PoseStack matrixStackIn, AMBufferSource bufferIn, int packedLightIn, EntityToucan entitylivingbaseIn, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
            if(entitylivingbaseIn.isEnchanted()){
                VertexConsumer vertexconsumer = ItemRenderer.getArmorFoilBuffer(bufferIn, RenderTypes.armorCutoutNoCull(TEXTURE_GOLDEN), true);
                this.getParentModel().renderToBufferCustom(matrixStackIn, vertexconsumer, packedLightIn, LivingEntityRenderer.getOverlayCoords(entitylivingbaseIn, 0.0F), -1);
            }
        }
    }

    static class LayerHeldItem extends AMRenderLayer<EntityToucan, ModelToucan> {

        public LayerHeldItem(RenderToucan render) {
            super(render);
        }

        public void render(PoseStack matrixStackIn, AMBufferSource bufferIn, int packedLightIn, EntityToucan entitylivingbaseIn, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
            ItemStack itemstack = entitylivingbaseIn.getItemBySlot(EquipmentSlot.MAINHAND);
            matrixStackIn.pushPose();
            if (entitylivingbaseIn.isBaby()) {
                matrixStackIn.scale(0.5F, 0.5F, 0.5F);
                matrixStackIn.translate(0.0D, 1.5D, 0D);
            }
            matrixStackIn.pushPose();
            translateToHand(matrixStackIn);
            matrixStackIn.translate(-0.07F, -0.1F, -0.25F);
            matrixStackIn.rotate(Axis.YP.rotationDegrees(-45F));
            matrixStackIn.rotate(Axis.XP.rotationDegrees(-90F));
            net.minecraft.client.renderer.item.ItemStackRenderState renderer = new net.minecraft.client.renderer.item.ItemStackRenderState();
            Minecraft.getInstance().getItemModelResolver().updateForLiving(renderer, itemstack, ItemDisplayContext.GROUND, entitylivingbaseIn);
                renderer.submit(matrixStackIn, this.submitNodeCollector, packedLightIn, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, 0);
            matrixStackIn.popPose();
            matrixStackIn.popPose();
        }

        protected void translateToHand(PoseStack matrixStack) {
            this.getParentModel().root.translateAndRotate(matrixStack);
            this.getParentModel().body.translateAndRotate(matrixStack);
            this.getParentModel().head.translateAndRotate(matrixStack);

        }
    }
}
