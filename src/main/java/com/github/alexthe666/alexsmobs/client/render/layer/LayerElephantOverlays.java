package com.github.alexthe666.alexsmobs.client.render.layer;

import com.github.alexthe666.alexsmobs.client.render.AMRenderLayer;

import net.minecraft.client.renderer.rendertype.RenderTypes;

import com.github.alexthe666.alexsmobs.client.model.ModelElephant;
import com.github.alexthe666.alexsmobs.client.render.RenderElephant;
import com.github.alexthe666.alexsmobs.entity.EntityElephant;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.github.alexthe666.alexsmobs.client.render.AMBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.DyeColor;

public class LayerElephantOverlays extends AMRenderLayer<EntityElephant, ModelElephant> {

    private static final Identifier[] ELEPHANT_DECOR_TEXTURES = new Identifier[]{Identifier.parse("alexsmobs:textures/entity/elephant/decor/white.png"), Identifier.parse("alexsmobs:textures/entity/elephant/decor/orange.png"), Identifier.parse("alexsmobs:textures/entity/elephant/decor/magenta.png"), Identifier.parse("alexsmobs:textures/entity/elephant/decor/light_blue.png"), Identifier.parse("alexsmobs:textures/entity/elephant/decor/yellow.png"), Identifier.parse("alexsmobs:textures/entity/elephant/decor/lime.png"), Identifier.parse("alexsmobs:textures/entity/elephant/decor/pink.png"), Identifier.parse("alexsmobs:textures/entity/elephant/decor/gray.png"), Identifier.parse("alexsmobs:textures/entity/elephant/decor/light_gray.png"), Identifier.parse("alexsmobs:textures/entity/elephant/decor/cyan.png"), Identifier.parse("alexsmobs:textures/entity/elephant/decor/purple.png"), Identifier.parse("alexsmobs:textures/entity/elephant/decor/blue.png"), Identifier.parse("alexsmobs:textures/entity/elephant/decor/brown.png"), Identifier.parse("alexsmobs:textures/entity/elephant/decor/green.png"), Identifier.parse("alexsmobs:textures/entity/elephant/decor/red.png"), Identifier.parse("alexsmobs:textures/entity/elephant/decor/black.png")};
    private static final Identifier TRADER_TEXTURE = Identifier.parse("alexsmobs:textures/entity/elephant/decor/trader.png");

    private static final Identifier TEXTURE_CHEST = Identifier.parse("alexsmobs:textures/entity/elephant/elephant_chest.png");
    private final ModelElephant model = new ModelElephant(0.5F);

    public LayerElephantOverlays(RenderElephant renderElephant) {
        super(renderElephant);
    }

    public void render(PoseStack matrixStackIn, AMBufferSource bufferIn, int packedLightIn, EntityElephant elephant, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        if(elephant.isChested()){
            VertexConsumer ivertexbuilder = bufferIn.getBuffer(RenderTypes.entityCutout(TEXTURE_CHEST));
            this.getParentModel().renderToBufferCustom(matrixStackIn, ivertexbuilder, packedLightIn, LivingEntityRenderer.getOverlayCoords(elephant, 0.0F), -1);
        }
        DyeColor lvt_11_1_ = elephant.getColor();
        if(lvt_11_1_ != null || elephant.isTrader()) {
            Identifier lvt_12_3_;
            if (!elephant.isTrader()) {
                lvt_12_3_ = ELEPHANT_DECOR_TEXTURES[lvt_11_1_.getId()];
            }else{
                lvt_12_3_ = TRADER_TEXTURE;
            }

            ((ModelElephant) this.getParentModel()).copyPropertiesTo(this.model);
            this.model.setupAnim(elephant, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            VertexConsumer lvt_13_1_ = bufferIn.getBuffer(RenderTypes.entityCutout(lvt_12_3_));
            this.model.renderToBufferCustom(matrixStackIn, lvt_13_1_, packedLightIn, OverlayTexture.NO_OVERLAY, -1);
        }
    }
}
