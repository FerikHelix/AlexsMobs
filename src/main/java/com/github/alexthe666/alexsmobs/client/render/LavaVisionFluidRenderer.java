package com.github.alexthe666.alexsmobs.client.render;

import com.github.alexthe666.alexsmobs.config.AMConfig;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.FluidRenderer;
import net.minecraft.client.renderer.block.FluidStateModelSet;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

/**
 * A custom fluid renderer that applies transparency to lava when the player has the LAVA_VISION effect.
 * Wraps the 26.4 {@link FluidRenderer.Output} to rewrite the tint alpha for lava quads.
 */
public class LavaVisionFluidRenderer extends FluidRenderer {

    public LavaVisionFluidRenderer(FluidStateModelSet fluidModels) {
        super(fluidModels);
    }

    @Override
    public void tesselate(BlockAndTintGetter level, BlockPos pos, FluidRenderer.Output output,
            BlockState blockState, FluidState fluidState) {
        if (fluidState.is(FluidTags.LAVA)) {
            int alpha = (int) ((float) AMConfig.lavaOpacity * 255.0F) << 24;
            FluidRenderer.Output wrapped = (layer, x, y, z, quad, tintColor, brightness, lightCoords) ->
                    output.put(layer, x, y, z, quad, (tintColor & 0x00FFFFFF) | alpha, brightness, lightCoords);
            super.tesselate(level, pos, wrapped, blockState, fluidState);
        } else {
            super.tesselate(level, pos, output, blockState, fluidState);
        }
    }
}
