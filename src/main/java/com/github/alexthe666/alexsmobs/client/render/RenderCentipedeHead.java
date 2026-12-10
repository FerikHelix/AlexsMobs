package com.github.alexthe666.alexsmobs.client.render;

import com.github.alexthe666.alexsmobs.client.render.AMRenderState;

import com.github.alexthe666.alexsmobs.client.model.ModelCaveCentipede;
import com.github.alexthe666.alexsmobs.client.render.layer.LayerCentipedeHeadEyes;
import com.github.alexthe666.alexsmobs.entity.EntityCentipedeHead;
import com.github.alexthe666.citadel.client.model.AdvancedEntityModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.ChatFormatting;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Pose;

public class RenderCentipedeHead extends AMMobRenderer<EntityCentipedeHead, AdvancedEntityModel<AMRenderState>> {
    private static final Identifier TEXTURE = Identifier.parse("alexsmobs:textures/entity/cave_centipede.png");

    public RenderCentipedeHead(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new ModelCaveCentipede<EntityCentipedeHead>(0), 0.5F);
        this.addLayer(new LayerCentipedeHeadEyes(this));
    }

    @Override
    protected void setupRotations(AMRenderState state, PoseStack stack, float yawIn, float tickDelta) {
        EntityCentipedeHead entity = (EntityCentipedeHead) state.entity;
        float pitchIn = state.ageInTicks;
        float partialTickTime = state.partialTick;
        if (entity.isFullyFrozen()) {
            yawIn += (float) (Math.cos((double) entity.tickCount * 3.25D) * Math.PI * (double) 0.4F);
        }

        Pose pose = entity.getPose();
        if (pose != Pose.SLEEPING) {
            stack.rotate(Axis.YP.rotationDegrees(180.0F - yawIn));
        }

        if (entity.deathTime > 0) {
            float f = ((float) entity.deathTime + partialTickTime - 1.0F) / 20.0F * 1.6F;
            f = Mth.sqrt(f);
            if (f > 1.0F) {
                f = 1.0F;
            }
            stack.translate(0, f * 1F, 0);
            stack.rotate(Axis.ZP.rotationDegrees(f * this.getFlipDegrees()));
        } else if (entity.hasCustomName()) {
            String s = ChatFormatting.stripFormatting(entity.getName().getString());
            if (("Dinnerbone".equals(s) || "Grumm".equals(s))) {
                stack.translate(0.0D, (double) (entity.getBbHeight() + 0.1F), 0.0D);
                stack.rotate(Axis.ZP.rotationDegrees(180.0F));
            }
        }
    }

    protected float getFlipDegrees() {
        return 180.0F;
    }

    public Identifier getTextureLocation(EntityCentipedeHead entity) {
        return TEXTURE;
    }
}
