package com.github.alexthe666.alexsmobs.mixin;

import com.github.alexthe666.alexsmobs.client.render.LavaVisionFluidRenderer;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.block.FluidStateModelSet;
import net.minecraft.client.resources.model.sprite.MaterialBaker;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.HashMap;
import java.util.Map;

/**
 * Vanilla pre-registers the lava fluid model before RegisterFluidModelsEvent fires, and
 * re-registering it throws, so the lava entry is replaced here with a copy carrying the
 * effect-gated lava-vision custom renderer.
 */
@Mixin(FluidStateModelSet.class)
public class MixinFluidStateModelSet {

    @Inject(method = "bake", at = @At("RETURN"), cancellable = true)
    private static void alexsmobs$installLavaVisionRenderer(MaterialBaker materials, CallbackInfoReturnable<Map<Fluid, FluidModel>> cir) {
        Map<Fluid, FluidModel> models = cir.getReturnValue();
        FluidModel lava = models.get(Fluids.LAVA);
        if (lava != null && lava.customRenderer() == null) {
            Map<Fluid, FluidModel> copy = new HashMap<>(models);
            copy.put(Fluids.LAVA, new FluidModel(lava.layer(), lava.stillMaterial(), lava.flowingMaterial(),
                    lava.overlayMaterial(), lava.fluidTintSource(), LavaVisionFluidRenderer.INSTANCE));
            cir.setReturnValue(copy);
        }
    }
}
