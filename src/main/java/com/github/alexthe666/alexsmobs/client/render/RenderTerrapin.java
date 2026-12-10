package com.github.alexthe666.alexsmobs.client.render;

import com.github.alexthe666.alexsmobs.client.render.AMRenderState;

import com.github.alexthe666.alexsmobs.client.render.AMRenderLayer;

import com.github.alexthe666.alexsmobs.client.model.ModelTerrapin;
import com.github.alexthe666.alexsmobs.entity.EntityTerrapin;
import com.github.alexthe666.alexsmobs.entity.util.TerrapinTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.github.alexthe666.alexsmobs.client.render.AMBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Pose;

public class RenderTerrapin extends AMMobRenderer<EntityTerrapin, ModelTerrapin> {

    private static final Identifier[] SHELL_TEXTURES = {
            Identifier.parse("alexsmobs:textures/entity/terrapin/overlay/terrapin_shell_pattern_0.png"),
            Identifier.parse("alexsmobs:textures/entity/terrapin/overlay/terrapin_shell_pattern_1.png"),
            Identifier.parse("alexsmobs:textures/entity/terrapin/overlay/terrapin_shell_pattern_2.png"),
            Identifier.parse("alexsmobs:textures/entity/terrapin/overlay/terrapin_shell_pattern_3.png"),
            Identifier.parse("alexsmobs:textures/entity/terrapin/overlay/terrapin_shell_pattern_4.png"),
            Identifier.parse("alexsmobs:textures/entity/terrapin/overlay/terrapin_shell_pattern_5.png")
    };
    private static final Identifier[] SKIN_PATTERN_TEXTURES = {
            Identifier.parse("alexsmobs:textures/entity/terrapin/overlay/terrapin_skin_pattern_0.png"),
            Identifier.parse("alexsmobs:textures/entity/terrapin/overlay/terrapin_skin_pattern_1.png"),
            Identifier.parse("alexsmobs:textures/entity/terrapin/overlay/terrapin_skin_pattern_2.png"),
            Identifier.parse("alexsmobs:textures/entity/terrapin/overlay/terrapin_skin_pattern_3.png")
    };

    public RenderTerrapin(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new ModelTerrapin(), 0.3F);
        this.addLayer(new TurtleOverlayLayer(this, 0));
        this.addLayer(new TurtleOverlayLayer(this, 1));
        this.addLayer(new TurtleOverlayLayer(this, 2));
    }

    protected void scale(EntityTerrapin entitylivingbaseIn, PoseStack matrixStackIn, float partialTickTime) {
    }


    public Identifier getTextureLocation(EntityTerrapin entity) {
        if(entity.isKoopa()){
            return TerrapinTypes.KOOPA.getTexture();
        }
        return entity.getTurtleType().getTexture();
    }

    protected void setupRotations(AMRenderState state, PoseStack stack, float yawIn, float tickDelta) {
        EntityTerrapin entity = (EntityTerrapin) state.entity;
        float pitchIn = state.ageInTicks;
        float partialTickTime = state.partialTick;
        if (entity.isFullyFrozen()) {
            yawIn += (float)(Math.cos((double)entity.tickCount * 3.25D) * Math.PI * (double)0.4F);
        }
        Pose pose = entity.getPose();
        if (pose != Pose.SLEEPING && !entity.isSpinning()) {
            stack.rotate(Axis.YP.rotationDegrees(180.0F - yawIn));
        }

        if (entity.deathTime > 0) {
            float f = ((float)entity.deathTime + partialTickTime - 1.0F) / 20.0F * 1.6F;
            f = Mth.sqrt(f);
            if (f > 1.0F) {
                f = 1.0F;
            }

            stack.rotate(Axis.ZP.rotationDegrees(f * this.getFlipDegrees()));
        } else if (entity.isAutoSpinAttack()) {
            stack.rotate(Axis.XP.rotationDegrees(-90.0F - entity.getXRot()));
            stack.rotate(Axis.YP.rotationDegrees(((float)entity.tickCount + partialTickTime) * -75.0F));
        } else if (pose == Pose.SLEEPING) {
        } else if (isEntityUpsideDown(entity)) {
            stack.translate(0.0D, (double)(entity.getBbHeight() + 0.1F), 0.0D);
            stack.rotate(Axis.ZP.rotationDegrees(180.0F));
        }
    }

    static class TurtleOverlayLayer extends AMRenderLayer<EntityTerrapin, ModelTerrapin> {

        private final int layer;

        public TurtleOverlayLayer(RenderTerrapin render, int layer) {
            super(render);
            this.layer = layer;
        }

        public void render(PoseStack matrixStackIn, AMBufferSource buffer, int packedLightIn, EntityTerrapin turtle, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
            if(turtle.getTurtleType() == TerrapinTypes.OVERLAY && !turtle.isKoopa()){
                Identifier tex = layer == 0 ? (turtle.isKoopa() ? TerrapinTypes.KOOPA.getTexture() : turtle.getTurtleType().getTexture()) : layer == 1 ? SHELL_TEXTURES[turtle.getShellType() % SHELL_TEXTURES.length] : SKIN_PATTERN_TEXTURES[turtle.getSkinType() % SKIN_PATTERN_TEXTURES.length];
                int color = layer == 0 ? turtle.getTurtleColor() : layer == 1 ? turtle.getShellColor() : turtle.getSkinColor();
                renderColoredCutoutModel(this.getParentModel(), tex, matrixStackIn, this.submitNodeCollector, packedLightIn, this.renderState, color | 0xFF000000, 1);
            }
        }
    }

}
