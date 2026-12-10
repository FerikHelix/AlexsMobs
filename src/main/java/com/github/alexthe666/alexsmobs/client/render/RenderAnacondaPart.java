package com.github.alexthe666.alexsmobs.client.render;

import com.github.alexthe666.alexsmobs.client.render.AMRenderState;

import com.github.alexthe666.alexsmobs.client.model.ModelAnaconda;
import com.github.alexthe666.alexsmobs.entity.EntityAnacondaPart;
import com.github.alexthe666.alexsmobs.entity.util.AnacondaPartIndex;
import com.github.alexthe666.citadel.client.model.AdvancedEntityModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.ChatFormatting;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Pose;

public class RenderAnacondaPart extends AMLivingEntityRenderer<EntityAnacondaPart, ModelAnaconda<EntityAnacondaPart>> {
    private final ModelAnaconda<EntityAnacondaPart> neckModel = new ModelAnaconda<>(AnacondaPartIndex.NECK);
    private final ModelAnaconda<EntityAnacondaPart> bodyModel = new ModelAnaconda<>(AnacondaPartIndex.BODY);
    private final ModelAnaconda<EntityAnacondaPart> tailModel = new ModelAnaconda<>(AnacondaPartIndex.TAIL);

    public RenderAnacondaPart(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new ModelAnaconda<>(AnacondaPartIndex.NECK), 0.3F);
    }

    protected void setupRotations(AMRenderState state, PoseStack stack, float yawIn, float tickDelta) {
        EntityAnacondaPart entity = (EntityAnacondaPart) state.entity;
        float pitchIn = state.ageInTicks;
        float partialTickTime = state.partialTick;
        float newYaw = entity.yHeadRot;
        if (entity.isFullyFrozen()) {
            newYaw += (float)(Math.cos((double)entity.tickCount * 3.25D) * Math.PI * (double)0.4F);
        }

        Pose pose = entity.getPose();
        if (pose != Pose.SLEEPING) {
         //   stack.rotate(Axis.YP.rotationDegrees(180.0F - yawIn));
            stack.rotate(Axis.YP.rotationDegrees(180.0F - newYaw));
            stack.rotate(Axis.XP.rotationDegrees(entity.getXRot()));
        }

        if (entity.deathTime > 0) {
            float f = ((float)entity.deathTime + partialTickTime - 1.0F) / 20.0F * 1.6F;
            f = Mth.sqrt(f);
            if (f > 1.0F) {
                f = 1.0F;
            }

            stack.rotate(Axis.ZP.rotationDegrees(f * this.getFlipDegrees()));
         } else if (entity.hasCustomName()) {
            String s = ChatFormatting.stripFormatting(entity.getName().getString());
            if (("Dinnerbone".equals(s) || "Grumm".equals(s))) {
                stack.translate(0.0D, (double)(entity.getBbHeight() + 0.1F), 0.0D);
                stack.rotate(Axis.ZP.rotationDegrees(180.0F));
            }
        }

    }

    protected boolean shouldShowName(EntityAnacondaPart entity, double distanceToCameraSq) {
        return super.shouldShowName(entity, distanceToCameraSq) && (entity.shouldShowName() || entity.hasCustomName() && entity == this.entityRenderDispatcher.crosshairPickEntity);
    }

    @Override
    protected void scale(AMRenderState state, PoseStack matrixStackIn) {
        EntityAnacondaPart part = (EntityAnacondaPart) state.entity;
        this.model = getModelForType(part.getPartType());
        matrixStackIn.scale(part.getScale(), part.getScale(), part.getScale());
    }

    private ModelAnaconda<EntityAnacondaPart> getModelForType(AnacondaPartIndex partType) {
        switch (partType){
            case BODY: return bodyModel;
            case NECK: return neckModel;
            case TAIL: return tailModel;
        }
        return bodyModel;
    }


    public Identifier getTextureLocation(EntityAnacondaPart entity) {
        return RenderAnaconda.getAnacondaTexture(entity.isYellow(), entity.isShedding());
    }
}
