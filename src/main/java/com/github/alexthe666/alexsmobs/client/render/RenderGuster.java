package com.github.alexthe666.alexsmobs.client.render;

import net.minecraft.client.renderer.rendertype.RenderTypes;

import com.github.alexthe666.alexsmobs.client.model.ModelGuster;
import com.github.alexthe666.alexsmobs.entity.EntityGuster;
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

public class RenderGuster extends AMMobRenderer<EntityGuster, ModelGuster> {
    private static final Identifier TEXTURE = Identifier.parse("alexsmobs:textures/entity/guster.png");
    private static final Identifier TEXTURE_GOOGLY = Identifier.parse("alexsmobs:textures/entity/guster_silly.png");
    private static final Identifier TEXTURE_EYES = Identifier.parse("alexsmobs:textures/entity/guster_eye.png");
    private static final Identifier TEXTURE_RED = Identifier.parse("alexsmobs:textures/entity/guster_red.png");
    private static final Identifier TEXTURE_SOUL = Identifier.parse("alexsmobs:textures/entity/guster_soul.png");
    private static final Identifier TEXTURE_SOUL_EYES = Identifier.parse("alexsmobs:textures/entity/guster_eye_soul.png");

    public RenderGuster(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new ModelGuster(), 0.25F);
        this.addLayer(new GusterEyesLayer(this));
    }

    @Nullable
    protected RenderType getRenderType(EntityGuster p_230496_1_, boolean p_230496_2_, boolean p_230496_3_, boolean p_230496_4_) {
        Identifier resourcelocation = this.getTextureLocation(p_230496_1_);
        if (p_230496_3_) {
            return RenderTypes.entityTranslucent(resourcelocation);
        } else if (p_230496_2_) {
            return RenderTypes.entityTranslucent(resourcelocation);
        } else {
            return p_230496_4_ ? RenderTypes.outline(resourcelocation) : null;
        }
    }


    public Identifier getTextureLocation(EntityGuster entity) {
        return entity.isGooglyEyes() ? TEXTURE_GOOGLY : entity.getVariant() == 2 ? TEXTURE_SOUL : entity.getVariant() == 1 ? TEXTURE_RED : TEXTURE;
    }

    static class GusterEyesLayer extends EyesLayer<AMRenderState, ModelGuster> {

        public GusterEyesLayer(RenderGuster p_i50928_1_) {
            super(p_i50928_1_);
        }

        @Override
        public void submit(PoseStack poseStack, net.minecraft.client.renderer.SubmitNodeCollector submitNodeCollector,
                int lightCoords, AMRenderState state, float yRot, float xRot) {
            EntityGuster entity = (EntityGuster) state.entity;
            if (!entity.isGooglyEyes()) {
                submitNodeCollector.order(1).submitModel(this.getParentModel(), state, poseStack,
                        entity.getVariant() == 2 ? AMRenderTypes.getEyesNoCull(TEXTURE_SOUL_EYES)
                                : AMRenderTypes.getEyesNoCull(TEXTURE_EYES),
                        lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
            }
        }

        public RenderType renderType() {
            return AMRenderTypes.getEyesNoCull(TEXTURE_EYES);
        }
    }
}
