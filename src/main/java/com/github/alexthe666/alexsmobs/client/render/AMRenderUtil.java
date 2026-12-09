package com.github.alexthe666.alexsmobs.client.render;

import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.LivingEntity;

/**
 * Small helpers shared by the legacy-style renderers.
 */
public final class AMRenderUtil {

    private AMRenderUtil() {
    }

    /**
     * Replacement for the removed {@code LivingEntityRenderer.getOverlayCoords(LivingEntity, float)}.
     */
    public static int getOverlayCoords(LivingEntity entity, float whiteOverlayProgress) {
        boolean hurt = entity.hurtTime > 0 || entity.deathTime > 0;
        return OverlayTexture.pack(OverlayTexture.u(whiteOverlayProgress), OverlayTexture.v(hurt));
    }
}
