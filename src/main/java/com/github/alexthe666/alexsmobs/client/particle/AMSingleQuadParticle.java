package com.github.alexthe666.alexsmobs.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

/**
 * Bridge for particles that used the removed no-sprite {@code TextureSheetParticle}
 * constructors. The real sprite is assigned by the subclass via
 * {@link SingleQuadParticle#setSpriteFromAge} before the particle is rendered.
 */
public abstract class AMSingleQuadParticle extends SingleQuadParticle {

    protected AMSingleQuadParticle(ClientLevel level, double x, double y, double z) {
        super(level, x, y, z, (TextureAtlasSprite) null);
    }

    protected AMSingleQuadParticle(ClientLevel level, double x, double y, double z, double xa, double ya, double za) {
        super(level, x, y, z, xa, ya, za, (TextureAtlasSprite) null);
    }

    @Override
    protected SingleQuadParticle.Layer getLayer() {
        return SingleQuadParticle.Layer.TRANSLUCENT;
    }
}
