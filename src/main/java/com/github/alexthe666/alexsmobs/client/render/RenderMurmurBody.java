package com.github.alexthe666.alexsmobs.client.render;

import net.minecraft.client.renderer.rendertype.RenderTypes;

import com.github.alexthe666.alexsmobs.client.model.ModelMurmurBody;
import com.github.alexthe666.alexsmobs.client.model.ModelMurmurHead;
import com.github.alexthe666.alexsmobs.client.model.ModelMurmurNeck;
import com.github.alexthe666.alexsmobs.entity.EntityMurmur;
import com.mojang.blaze3d.vertex.PoseStack;
import com.github.alexthe666.alexsmobs.client.render.AMBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import com.mojang.math.Axis;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class RenderMurmurBody extends AMMobRenderer<EntityMurmur, ModelMurmurBody> {
    public static final Identifier TEXTURE = Identifier.parse("alexsmobs:textures/entity/murmur.png");
    public static final Identifier TEXTURE_ANGRY = Identifier.parse("alexsmobs:textures/entity/murmur_angry.png");
    public static boolean renderWithHead = false;
    private static final ModelMurmurNeck NECK_MODEL = new ModelMurmurNeck();
    private static final ModelMurmurHead HEAD_MODEL = new ModelMurmurHead();

    public RenderMurmurBody(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new ModelMurmurBody(), 0.5F);
    }

    protected void scale(EntityMurmur entitylivingbaseIn, PoseStack matrixStackIn, float partialTickTime) {
        matrixStackIn.scale(0.85F, 0.85F, 0.85F);
    }

    public void render(EntityMurmur body, float entityYaw, float partialTicks, PoseStack matrixStackIn, AMBufferSource bufferIn, int packedLightIn) {
        super.render(body, entityYaw, partialTicks, matrixStackIn, bufferIn, packedLightIn);
        if (renderWithHead || body.shouldRenderFakeHead()) {
            float f = Mth.rotLerp(partialTicks, body.yBodyRotO, body.yBodyRot);
            float f7 = body.tickCount + partialTicks;
            Identifier loc = this.getTextureLocation(body);
            AMRenderState state = new AMRenderState();
            state.entity = body;
            state.hasRedOverlay = body.hurtTime > 0;
            int overlayCoords = getOverlayCoords(state, 0.0F);
            matrixStackIn.pushPose();
            matrixStackIn.rotateDegrees(Axis.YP, 180.0F - f);
            matrixStackIn.scale(-1.0F, -1.0F, 1.0F);
            matrixStackIn.pushPose();
            matrixStackIn.translate(0, -2.9F, 0);
            scale(body, matrixStackIn, partialTicks);
            HEAD_MODEL.resetToDefaultPose();
            HEAD_MODEL.animateHair(f7);
            HEAD_MODEL.renderToBufferCustom(matrixStackIn, bufferIn.getBuffer(RenderTypes.entityCutout(loc)), packedLightIn, overlayCoords, -1);
            matrixStackIn.translate(0, 0.5F, 0);
            NECK_MODEL.resetToDefaultPose();
            NECK_MODEL.setAttributes(0.5F, 0, 0, 0);
            NECK_MODEL.renderToBufferCustom(matrixStackIn, bufferIn.getBuffer(RenderTypes.entityCutout(loc)), packedLightIn, overlayCoords, -1);
            matrixStackIn.popPose();
            matrixStackIn.popPose();
        }
    }

    public Identifier getTextureLocation(EntityMurmur entity) {
        return entity.isAngry() ? TEXTURE_ANGRY : TEXTURE;
    }
}
