package com.github.alexthe666.alexsmobs.client.render;

import net.minecraft.client.renderer.rendertype.RenderTypes;

import com.github.alexthe666.alexsmobs.client.model.ModelEnderiophage;
import com.github.alexthe666.alexsmobs.entity.EntityEnderiophage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.github.alexthe666.alexsmobs.client.render.AMBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

import javax.annotation.Nullable;

public class RenderEnderiophage extends AMMobRenderer<EntityEnderiophage, ModelEnderiophage> {
    private static final Identifier TEXTURE = Identifier.parse("alexsmobs:textures/entity/enderiophage.png");
    private static final Identifier TEXTURE_GLOW = Identifier.parse("alexsmobs:textures/entity/enderiophage_glow.png");
    private static final Identifier TEXTURE_OVERWORLD = Identifier.parse("alexsmobs:textures/entity/enderiophage_overworld.png");
    private static final Identifier TEXTURE_OVERWORLD_GLOW = Identifier.parse("alexsmobs:textures/entity/enderiophage_overworld_glow.png");
    private static final Identifier TEXTURE_NETHER = Identifier.parse("alexsmobs:textures/entity/enderiophage_nether.png");
    private static final Identifier TEXTURE_NETHER_GLOW = Identifier.parse("alexsmobs:textures/entity/enderiophage_nether_glow.png");

    public RenderEnderiophage(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new ModelEnderiophage(), 0.5F);
        this.addLayer(new EnderiophageEyesLayer(this));
    }

    @Nullable
    @Override
    protected RenderType getRenderType(EntityEnderiophage p_230496_1_, boolean p_230496_2_, boolean p_230496_3_, boolean p_230496_4_) {
        Identifier resourcelocation = this.getTextureLocation(p_230496_1_);
        if (p_230496_3_) {
            return RenderTypes.entityTranslucentCull(resourcelocation);
        } else if (p_230496_2_) {
            return RenderTypes.entityTranslucent(resourcelocation);
        } else {
            return p_230496_4_ ? RenderTypes.outline(resourcelocation) : null;
        }
    }

    protected void scale(EntityEnderiophage entitylivingbaseIn, PoseStack matrixStackIn, float partialTickTime) {
        float scale = entitylivingbaseIn.prevEnderiophageScale + (entitylivingbaseIn.getPhageScale() - entitylivingbaseIn.prevEnderiophageScale) * partialTickTime;
        matrixStackIn.scale(0.8F * scale, 0.8F * scale, 0.8F * scale);
    }


    public Identifier getTextureLocation(EntityEnderiophage entity) {
        return entity.getVariant() == 2 ? TEXTURE_NETHER : entity.getVariant() == 1 ? TEXTURE_OVERWORLD : TEXTURE;
    }

    static class EnderiophageEyesLayer extends EyesLayer<AMRenderState, ModelEnderiophage> {

        public EnderiophageEyesLayer(RenderEnderiophage p_i50928_1_) {
            super(p_i50928_1_);
        }


        @Override
        public void submit(PoseStack poseStack, net.minecraft.client.renderer.SubmitNodeCollector submitNodeCollector,
                int lightCoords, AMRenderState state, float yRot, float xRot) {
            EntityEnderiophage entity = (EntityEnderiophage) state.entity;
            submitNodeCollector.order(1).submitModel(this.getParentModel(), state, poseStack,
                    this.getRenderType(entity), lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        }

        @Override
        public RenderType renderType() {
            return AMRenderTypes.getGhost(TEXTURE_GLOW);
        }

        public RenderType getRenderType(EntityEnderiophage entity) {
            return AMRenderTypes.getGhost(entity.getVariant() == 2 ? TEXTURE_NETHER_GLOW : entity.getVariant() == 1 ? TEXTURE_OVERWORLD_GLOW : TEXTURE_GLOW);
        }
    }

}
