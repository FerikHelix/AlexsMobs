package com.github.alexthe666.alexsmobs.client.render;

import net.minecraft.client.renderer.rendertype.RenderTypes;

import com.github.alexthe666.alexsmobs.client.model.ModelStraddleboard;
import com.github.alexthe666.alexsmobs.entity.EntityStraddleboard;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.github.alexthe666.alexsmobs.client.render.AMBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;

import static net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY;

public class RenderStraddleboard extends AMEntityRenderer<EntityStraddleboard> {
    private static final Identifier TEXTURE_OVERLAY = Identifier
            .parse("alexsmobs:textures/entity/straddleboard_overlay.png");
    private static final Identifier TEXTURE = Identifier
            .parse("alexsmobs:textures/entity/straddleboard.png");
    private static final ModelStraddleboard BOARD_MODEL = new ModelStraddleboard();

    public RenderStraddleboard(EntityRendererProvider.Context renderManager) {
        super(renderManager);
    }

    @Override
    public Identifier getTextureLocation(EntityStraddleboard entity) {
        return TEXTURE;
    }

    @Override
    public void render(EntityStraddleboard entityIn, float entityYaw, float partialTicks, PoseStack matrixStackIn,
            AMBufferSource bufferIn, int packedLightIn) {
        matrixStackIn.pushPose();
        matrixStackIn.rotate(new Quaternionf().rotateY(180F * Mth.DEG_TO_RAD));
        matrixStackIn
                .rotate(Axis.YN.rotationDegrees(Mth.lerp(partialTicks, entityIn.yRotO, entityIn.getYRot()) + 180));
        matrixStackIn.rotate(Axis.XP.rotationDegrees(Mth.lerp(partialTicks, entityIn.xRotO, entityIn.getXRot())));
        matrixStackIn.pushPose();
        boolean lava = entityIn.isVehicle();
        float f2 = entityIn.getRockingAngle(partialTicks);
        if (!Mth.equal(f2, 0.0F)) {
            matrixStackIn.rotate(Axis.ZP.rotationDegrees(entityIn.getRockingAngle(partialTicks)));
        }
        int k = entityIn.getColor();
        float r = (float) (k >> 16 & 255) / 255.0F;
        float g = (float) (k >> 8 & 255) / 255.0F;
        float b = (float) (k & 255) / 255.0F;
        float boardRot = entityIn.prevBoardRot + partialTicks * (entityIn.getBoardRot() - entityIn.prevBoardRot);
        matrixStackIn.rotate(Axis.ZP.rotationDegrees(boardRot));
        matrixStackIn.rotate(Axis.XP.rotationDegrees(180));
        matrixStackIn.translate(0, -1.5F - Math.abs(boardRot * 0.007F) - (lava ? 0 : 0.25F), 0);
        BOARD_MODEL.animateBoard(entityIn, entityIn.tickCount + partialTicks);
        VertexConsumer ivertexbuilder2 = bufferIn.getBuffer(RenderTypes.entityCutout(TEXTURE_OVERLAY));
        BOARD_MODEL.renderToBufferCustom(matrixStackIn, ivertexbuilder2, packedLightIn, NO_OVERLAY,
                AMColorUtil.packColor(r, g, b, 1.0F));
        VertexConsumer ivertexbuilder = bufferIn.getBuffer(RenderTypes.entityCutout(TEXTURE));
        BOARD_MODEL.renderToBufferCustom(matrixStackIn, ivertexbuilder, packedLightIn, NO_OVERLAY, -1);
        matrixStackIn.popPose();
        matrixStackIn.popPose();

    }

}
