package com.github.alexthe666.alexsmobs.client.render;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;

/**
 * No-op renderer kept for compatibility; renders nothing for its entity.
 */
public class RenderNothing extends AMEntityRenderer<LivingEntity> {

    public RenderNothing(EntityRendererProvider.Context context) {
        super(context);
    }

    public Identifier getTextureLocation(AMRenderState state) {
        return null;
    }
}
