package com.github.alexthe666.alexsmobs.client.render;

import net.minecraft.client.renderer.rendertype.RenderTypes;

import com.github.alexthe666.alexsmobs.client.model.ModelTiger;
import com.github.alexthe666.alexsmobs.client.render.layer.LayerTigerEyes;
import com.github.alexthe666.alexsmobs.entity.EntityTiger;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class RenderTiger extends AMMobRenderer<EntityTiger, ModelTiger> {
    private static final Identifier TEXTURE = Identifier.parse("alexsmobs:textures/entity/tiger/tiger.png");
    private static final Identifier TEXTURE_ANGRY = Identifier
            .parse("alexsmobs:textures/entity/tiger/tiger_angry.png");
    private static final Identifier TEXTURE_SLEEPING = Identifier
            .parse("alexsmobs:textures/entity/tiger/tiger_sleeping.png");
    private static final Identifier TEXTURE_WHITE = Identifier
            .parse("alexsmobs:textures/entity/tiger/tiger_white.png");
    private static final Identifier TEXTURE_ANGRY_WHITE = Identifier
            .parse("alexsmobs:textures/entity/tiger/tiger_white_angry.png");
    private static final Identifier TEXTURE_SLEEPING_WHITE = Identifier
            .parse("alexsmobs:textures/entity/tiger/tiger_white_sleeping.png");

    public RenderTiger(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new ModelTiger(), 0.6F);
        this.addLayer(new LayerTigerEyes(this));
    }

    @Override
    public void extractRenderState(EntityTiger entity, AMRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        float stealthLevel = entity.prevStealthProgress
                + (entity.stealthProgress - entity.prevStealthProgress) * partialTicks;
        state.shadowRadius = 0.6F * (1 - stealthLevel * 0.1F);
    }

    @Override
    protected int getModelTint(AMRenderState state) {
        EntityTiger tiger = (EntityTiger) state.entity;
        float stealthLevel = tiger.prevStealthProgress
                + (tiger.stealthProgress - tiger.prevStealthProgress) * state.partialTick;
        int alpha = (int) (Math.clamp(1 - stealthLevel * 0.1F, 0.0F, 1.0F) * 255.0F);
        return alpha << 24 | 0xFFFFFF;
    }

    @Override
    protected RenderType getRenderType(AMRenderState state, boolean isBodyVisible, boolean forceTransparent,
            boolean appearGlowing) {
        EntityTiger tiger = (EntityTiger) state.entity;
        if (tiger.isStealth()) {
            return RenderTypes.entityTranslucentCull(this.getTextureLocation(tiger));
        }
        return super.getRenderType(state, isBodyVisible, forceTransparent, appearGlowing);
    }

    public Identifier getTextureLocation(EntityTiger entity) {
        if (entity.isSleeping()) {
            return entity.isWhite() ? TEXTURE_SLEEPING_WHITE : TEXTURE_SLEEPING;
        } else if (entity.getRemainingPersistentAngerTime() > 0) {
            return entity.isWhite() ? TEXTURE_ANGRY_WHITE : TEXTURE_ANGRY;
        } else {
            return entity.isWhite() ? TEXTURE_WHITE : TEXTURE;
        }
    }
}
