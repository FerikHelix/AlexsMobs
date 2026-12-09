package com.github.alexthe666.alexsmobs.client.render;

import com.github.alexthe666.alexsmobs.client.render.AMRenderState;

import com.github.alexthe666.alexsmobs.client.model.ModelCrimsonMosquito;
import com.github.alexthe666.alexsmobs.client.render.layer.LayerCrimsonMosquitoBlood;
import com.github.alexthe666.alexsmobs.entity.EntityCrimsonMosquito;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class RenderCrimsonMosquito extends AMMobRenderer<EntityCrimsonMosquito, ModelCrimsonMosquito> {
    private static final Identifier TEXTURE = Identifier.parse("alexsmobs:textures/entity/crimson_mosquito.png");
    private static final Identifier TEXTURE_SICK = Identifier.parse("alexsmobs:textures/entity/crimson_mosquito_blue.png");
    private static final Identifier TEXTURE_FLY = Identifier.parse("alexsmobs:textures/entity/crimson_mosquito_fly.png");
    private static final Identifier TEXTURE_SICK_FLY = Identifier.parse("alexsmobs:textures/entity/crimson_mosquito_fly_blue.png");

    public RenderCrimsonMosquito(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new ModelCrimsonMosquito(), 0.6F);
        this.addLayer(new LayerCrimsonMosquitoBlood(this));
    }

    protected void scale(EntityCrimsonMosquito entitylivingbaseIn, PoseStack matrixStackIn, float partialTickTime) {
        float mosScale = entitylivingbaseIn.prevMosquitoScale + (entitylivingbaseIn.getMosquitoScale() - entitylivingbaseIn.prevMosquitoScale) * partialTickTime;
        matrixStackIn.scale(mosScale * 1.2F, mosScale * 1.2F, mosScale * 1.2F);
    }

    protected boolean isShaking(EntityCrimsonMosquito fly) {
        return fly.isSick() || fly.getFleeingEntityId() != -1;
    }

    protected void setupRotations(AMRenderState state, PoseStack matrixStackIn, float rotationYaw, float tickDelta) {
        EntityCrimsonMosquito entityLiving = (EntityCrimsonMosquito) state.entity;
        float ageInTicks = state.ageInTicks;
        float partialTicks = state.partialTick;
        if (entityLiving.isFullyFrozen()) {
            rotationYaw += (float) (Math.cos((double) entityLiving.tickCount * 7F) * Math.PI * (double) 0.9F);
            float vibrate = 0.05F * entityLiving.getMosquitoScale();
            matrixStackIn.translate((entityLiving.getRandom().nextFloat() - 0.5F) * vibrate, (entityLiving.getRandom().nextFloat() - 0.5F) * vibrate, (entityLiving.getRandom().nextFloat() - 0.5F) * vibrate);
        }
        super.setupRotations(state, matrixStackIn, rotationYaw, tickDelta);
    }

    public Identifier getTextureLocation(EntityCrimsonMosquito entity) {
        if (entity.isSick()) {
            return entity.isFromFly() ? TEXTURE_SICK_FLY : TEXTURE_SICK;
        }
        return entity.isFromFly() ? TEXTURE_FLY : TEXTURE;
    }
}
