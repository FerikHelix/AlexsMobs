package com.github.alexthe666.alexsmobs.client.render.tile;

import com.github.alexthe666.alexsmobs.client.render.AMBlockEntityRenderer;

import net.minecraft.client.renderer.rendertype.RenderTypes;

import com.github.alexthe666.alexsmobs.block.BlockEndPirateFlag;
import com.github.alexthe666.alexsmobs.client.model.ModelEndPirateFlag;
import com.github.alexthe666.alexsmobs.tileentity.TileEntityEndPirateFlag;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.github.alexthe666.alexsmobs.client.render.AMBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;

public class RenderEndPirateFlag<T extends TileEntityEndPirateFlag> extends AMBlockEntityRenderer<T> {

    private static final Identifier TEXTURE = Identifier
            .parse("alexsmobs:textures/entity/end_pirate/flag.png");
    private static final ModelEndPirateFlag FLAG_MODEL = new ModelEndPirateFlag();

    public RenderEndPirateFlag(Context rendererDispatcherIn) {
    }

    @Override
    public void render(T tileEntityIn, float partialTicks, PoseStack matrixStackIn, AMBufferSource bufferIn,
            int combinedLightIn, int combinedOverlayIn) {
        matrixStackIn.pushPose();
        Direction dir = tileEntityIn.getBlockState().getValue(BlockEndPirateFlag.FACING);
        switch (dir) {
            case NORTH -> matrixStackIn.translate(0.5, 1.5F, 0.5F);
            case EAST -> matrixStackIn.translate(0.5F, 1.5F, 0.5F);
            case SOUTH -> matrixStackIn.translate(0.5, 1.5F, 0.5F);
            case WEST -> matrixStackIn.translate(0.5F, 1.5F, 0.5F);
        }
        matrixStackIn.rotate(dir.getOpposite().getRotation());
        matrixStackIn.rotate(Axis.XP.rotationDegrees(90.0F));
        matrixStackIn.rotate(Axis.YN.rotationDegrees(dir.getAxis() == Direction.Axis.Y ? -90.0F : 90.0F));
        matrixStackIn.pushPose();
        FLAG_MODEL.renderFlag(tileEntityIn, partialTicks);
        FLAG_MODEL.renderToBufferCustom(matrixStackIn, bufferIn.getBuffer(RenderTypes.entityCutout(TEXTURE)),
                combinedLightIn, combinedOverlayIn, -1);
        matrixStackIn.popPose();
        matrixStackIn.popPose();
    }
}
