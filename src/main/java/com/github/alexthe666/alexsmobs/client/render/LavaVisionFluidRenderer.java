package com.github.alexthe666.alexsmobs.client.render;

import com.github.alexthe666.alexsmobs.config.AMConfig;
import com.github.alexthe666.alexsmobs.effect.AMEffectRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.FluidRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.client.fluid.CustomFluidRenderer;

/**
 * Effect-gated custom lava renderer: while the local player has LAVA_VISION, lava quads are
 * emitted with their tint alpha replaced by the configured lava-vision opacity; otherwise
 * vanilla rendering runs unchanged (returns {@code false}).
 */
public class LavaVisionFluidRenderer implements CustomFluidRenderer {

    public static final LavaVisionFluidRenderer INSTANCE = new LavaVisionFluidRenderer();

    @Override
    public boolean renderFluid(FluidRenderer fluidRenderer, FluidState fluidState, BlockAndTintGetter getter,
            BlockPos pos, FluidRenderer.Output output, BlockState blockState) {
        var player = Minecraft.getInstance().player;
        if (player == null || !player.hasEffect(AMEffectRegistry.LAVA_VISION)) {
            return false;
        }
        if (fluidState.is(FluidTags.LAVA)) {
            int alpha = (int) ((float) AMConfig.lavaOpacity * 255.0F) << 24;
            FluidRenderer.Output wrapped = (layer, x, y, z, quad, tintColor, brightness, lightCoords) ->
                    output.put(layer, x, y, z, quad, (tintColor & 0x00FFFFFF) | alpha, brightness, lightCoords);
            fluidRenderer.tesselate(getter, pos, wrapped, blockState, fluidState);
            return true;
        }
        return false;
    }
}
