package com.github.alexthe666.alexsmobs.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

/**
 * 26.4 renders particles as atlas quads, so this uses the particle sprite set directly.
 */
public class ParticleStaticSpark extends AMSingleQuadParticle {

    private final SpriteSet sprites;
    private int decrement = 1;
    private int textureIndex = 0;
    private float size;

    private ParticleStaticSpark(ClientLevel level, double x, double y, double z, double motionX, double motionY,
            double motionZ, SpriteSet sprites) {
        super(level, x, y, z, motionX, motionY, motionZ);
        this.sprites = sprites;
        this.gravity = 0.0F;
        this.lifetime = 10 + this.random.nextInt(15);
        this.textureIndex = Math.clamp(this.random.nextInt(sprites.size()), 0, sprites.size() - 1);
        this.decrement = this.textureIndex > 0 ? Math.max(1, this.lifetime / this.textureIndex) : this.lifetime;
        this.size = this.random.nextFloat() * 0.2F + 0.2F;
        this.quadSize = this.size;
        this.setSprite(sprites.get(this.textureIndex, sprites.size()));
    }

    @Override
    public void tick() {
        super.tick();
        this.xd *= 0.97D;
        this.yd *= 0.97D;
        this.zd *= 0.97D;
        if (this.textureIndex > 0 && this.age % this.decrement == 0) {
            this.textureIndex--;
            this.setSprite(this.sprites.get(this.textureIndex, this.sprites.size()));
        }
        if (this.size > 0.2F) {
            this.size -= 0.015F;
            this.quadSize = this.size;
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
            return new ParticleStaticSpark(level, x, y, z, xSpeed, ySpeed, zSpeed, this.sprites);
        }
    }
}
