package com.github.alexthe666.alexsmobs.client.render.tile;

import com.github.alexthe666.alexsmobs.client.render.AMBlockEntityRenderer;

import net.minecraft.client.renderer.rendertype.RenderTypes;

import com.github.alexthe666.alexsmobs.block.BlockEndPirateAnchorWinch;
import com.github.alexthe666.alexsmobs.client.model.ModelEndPirateAnchorChain;
import com.github.alexthe666.alexsmobs.client.model.ModelEndPirateAnchorWinch;
import com.github.alexthe666.alexsmobs.tileentity.TileEntityEndPirateAnchorWinch;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.github.alexthe666.alexsmobs.client.render.AMBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.resources.Identifier;

public class RenderEndPirateAnchorWinch<T extends TileEntityEndPirateAnchorWinch> extends AMBlockEntityRenderer<T> {

    private static final Identifier TEXTURE = Identifier
            .parse("alexsmobs:textures/entity/end_pirate/anchor_winch.png");
    private static final Identifier TEXTURE_CHAIN = Identifier
            .parse("alexsmobs:textures/entity/end_pirate/anchor_chain.png");
    private static final ModelEndPirateAnchorWinch WINCH_MODEL = new ModelEndPirateAnchorWinch();
    private static final ModelEndPirateAnchorChain CHAIN_MODEL = new ModelEndPirateAnchorChain();

    public RenderEndPirateAnchorWinch(Context rendererDispatcherIn) {
    }

    @Override
    public void render(T tileEntityIn, float partialTicks, PoseStack matrixStackIn, AMBufferSource bufferIn,
            int combinedLightIn, int combinedOverlayIn) {
        matrixStackIn.pushPose();
        boolean east = tileEntityIn.getBlockState().getValue(BlockEndPirateAnchorWinch.EASTORWEST);
        matrixStackIn.translate(0.5F, 1.5F, 0.5F);
        matrixStackIn.pushPose();
        matrixStackIn.rotate(Axis.XP.rotationDegrees(180.0F));
        if (east) {
            matrixStackIn.rotate(Axis.YP.rotationDegrees(90.0F));
        }
        boolean flag = false;
        matrixStackIn.pushPose();
        if (!tileEntityIn.isAnchorEW()) {
            matrixStackIn.rotate(Axis.YP.rotationDegrees(90.0F));
        }
        float bottomOfChain = tileEntityIn.getChainLength(partialTicks);
        for (float i = 0; i < tileEntityIn.getChainLengthForRender(); i += 0.5F) {
            matrixStackIn.pushPose();
            float moveDown = Math.max(bottomOfChain - i, 0);
            matrixStackIn.translate(0, 0.1F + moveDown, 0);
            // if (i == 0) {
            // float leftovers = 1F - bottomOfChain % 0.5F;
            // }
            if (flag) {
                matrixStackIn.rotate(Axis.YP.rotationDegrees(90.0F));
            }
            if (moveDown <= 1F) {
                float modulatedScale = 0.5F + moveDown * 0.5F;
                matrixStackIn.translate(0, (1F - moveDown) * 0.5F, 0);
                matrixStackIn.scale(modulatedScale, modulatedScale, modulatedScale);
            }
            CHAIN_MODEL.renderToBufferCustom(matrixStackIn, bufferIn.getBuffer(RenderTypes.entityCutout(TEXTURE_CHAIN)),
                    combinedLightIn, combinedOverlayIn, -1);
            CHAIN_MODEL.renderToBufferCustom(matrixStackIn, bufferIn.getBuffer(RenderTypes.eyes(TEXTURE_CHAIN)),
                    combinedLightIn, combinedOverlayIn, -1);
            matrixStackIn.popPose();
            flag = !flag;
        }
        matrixStackIn.popPose();
        WINCH_MODEL.renderAnchor(tileEntityIn, partialTicks, east);
        WINCH_MODEL.renderToBufferCustom(matrixStackIn, bufferIn.getBuffer(RenderTypes.entityCutout(TEXTURE)), combinedLightIn,
                combinedOverlayIn, -1);
        WINCH_MODEL.renderToBufferCustom(matrixStackIn, bufferIn.getBuffer(RenderTypes.eyes(TEXTURE)), combinedLightIn,
                combinedOverlayIn, -1);
        matrixStackIn.popPose();
        matrixStackIn.popPose();

        if (tileEntityIn.hasAnchor()) {
            matrixStackIn.pushPose();
            matrixStackIn.translate(0.5F, -1.5F - bottomOfChain, 0.5F);
            matrixStackIn.pushPose();
            matrixStackIn.rotate(Axis.XP.rotationDegrees(180.0F));
            if (tileEntityIn.isAnchorEW()) {
                matrixStackIn.rotate(Axis.YP.rotationDegrees(90.0F));
            }
            RenderEndPirateAnchor.ANCHOR_MODEL.resetToDefaultPose();
            RenderEndPirateAnchor.ANCHOR_MODEL.renderToBufferCustom(matrixStackIn,
                    bufferIn.getBuffer(RenderTypes.entityCutout(RenderEndPirateAnchor.TEXTURE_ANCHOR)), combinedLightIn,
                    combinedOverlayIn, -1);
            RenderEndPirateAnchor.ANCHOR_MODEL.renderToBufferCustom(matrixStackIn,
                    bufferIn.getBuffer(RenderTypes.eyes(RenderEndPirateAnchor.TEXTURE_ANCHOR_GLOW)), combinedLightIn,
                    combinedOverlayIn, -1);

            matrixStackIn.popPose();
            matrixStackIn.popPose();
        }
    }

    public boolean shouldRenderOffScreen(T entity) {
        return true;
    }

    public int getViewDistance() {
        return 256;
    }
}
