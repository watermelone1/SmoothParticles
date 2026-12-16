package net.fatcactis;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

public class GravityBlock extends SingleQuadParticle {
    MathUtil<Float> rng = new MathUtil<>();

    protected GravityBlock(ClientLevel level, double xCoord, double yCoord, double zCoord,
                           SpriteSet spriteSet, double xd, double yd, double zd) {
        super(level, xCoord, yCoord, zCoord, xd, yd, zd, spriteSet.get(level.getRandom()));
        this.friction = 0.9F;
        this.xd = xd * 1.25;
        this.yd = yd * 1.25;
        this.zd = zd * 1.25;
        this.quadSize *= 0.75F;
        this.lifetime = 25;



        this.rCol = 1f;
        this.gCol = 1f;
        this.bCol = 1f;


        this.rotationDirection = (float) rng.getRandom(1f, 2f, -1f, -2f);
        //dont worry about this stupid

    }

    @Override
    public void tick() {
        super.tick();
        rotate();
        move();
        fadeOut();
    }

    private float rotationDirection;

    protected void rotate() {
        if (!this.onGround) {
            this.roll += this.rotationDirection / 40;
        }
        this.oRoll = this.roll;

    }

    void move() {
        yd = yd - 0.012;
    }

    void fadeOut() {
        this.alpha = (float) MathUtil.flipAroundNumber(easeOut(this.age, this.lifetime), 0.5);
    }

    public static float easeOut(float t, float b, float c, float d) {
        return c * (t /= d) * t + b;
    }

    public static float easeOut(float t, float d) {
        return (t /= d) * t;
    }

    @Override
    public SingleQuadParticle.Layer getLayer() {
        return SingleQuadParticle.Layer.TRANSLUCENT;
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet spriteProvider;

        public Factory(SpriteSet spriteProvider) {
            this.spriteProvider = spriteProvider;
        }

        public Particle createParticle(SimpleParticleType defaultParticleType, ClientLevel clientWorld, double d, double e, double f, double g, double h, double i, RandomSource random) {
            return new GravityBlock(clientWorld, d, e, f, this.spriteProvider, g, h, i);
        }
    }
}
