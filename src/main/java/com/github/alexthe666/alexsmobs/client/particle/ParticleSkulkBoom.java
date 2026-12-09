package com.github.alexthe666.alexsmobs.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

/**
 * 26.4 renders particles as atlas quads. The expanding skulk boom is kept as a scaled sprite quad.
 */
public class ParticleSkulkBoom extends AMSingleQuadParticle {

    private final float sizeStep;
    private final float alphaDecrease;

    private ParticleSkulkBoom(ClientLevel level, double x, double y, double z, double motionX, double motionY,
            double motionZ, SpriteSet sprites) {
        super(level, x, y, z, motionX, motionY, motionZ);
        this.gravity = 0.0F;
        this.lifetime = 20 + this.random.nextInt(20);
        this.alphaDecrease = 1F / (float) Math.max(this.lifetime, 1F);
        this.sizeStep = 0.3F;
        this.quadSize = 0.3F;
        this.setSprite(sprites.first());
    }

    @Override
    public void tick() {
        super.tick();
        this.quadSize += this.sizeStep;
        this.xd *= 0.1D;
        this.yd *= 0.8D;
        this.zd *= 0.1D;
        if (this.alpha > 0.0F) {
            this.alpha = Math.max(this.alpha - this.alphaDecrease, 0.0F);
        }
    }

    public static class Factory implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public Factory(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z,
                double xSpeed, double ySpeed, double zSpeed, RandomSource random) {
            return new ParticleSkulkBoom(level, x, y, z, xSpeed, ySpeed, zSpeed, this.sprites);
        }
    }
}
