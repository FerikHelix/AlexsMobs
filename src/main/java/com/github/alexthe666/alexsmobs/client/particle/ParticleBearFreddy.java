package com.github.alexthe666.alexsmobs.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

/**
 * 26.4 particles render through the quad particle pipeline, which only supports atlas sprites.
 * The old model based Freddy particle is reduced to a sprite quad.
 */
public class ParticleBearFreddy extends AMSingleQuadParticle {

    private ParticleBearFreddy(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed,
            double zSpeed, SpriteSet sprites) {
        super(level, x, y, z, xSpeed, ySpeed, zSpeed);
        this.lifetime = 20 + this.random.nextInt(10);
        this.quadSize = 0.8F;
        this.gravity = 0.0F;
        this.setSpriteFromAge(sprites);
    }

    @Override
    public Particle scale(float scale) {
        this.quadSize *= scale;
        return this;
    }

    public static class Factory implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public Factory(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z,
                double xSpeed, double ySpeed, double zSpeed, RandomSource random) {
            return new ParticleBearFreddy(level, x, y, z, xSpeed, ySpeed, zSpeed, this.sprites);
        }
    }
}
