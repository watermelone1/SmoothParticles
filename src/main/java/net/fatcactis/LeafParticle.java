package net.fatcactis;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import org.jetbrains.annotations.Nullable;

public class LeafParticle extends GravityBlock{
    protected LeafParticle(ClientLevel level, double xCoord, double yCoord, double zCoord, SpriteSet spriteSet, double xd, double yd, double zd) {
        super(level, xCoord, yCoord, zCoord, spriteSet, xd, yd, zd);
    }

    @Override
    public void tick() {
        super.tick();
        int color = BiomeColors.getAverageFoliageColor(level, new BlockPos((int) this.x, (int) this.y, (int) this.z));
        float r = (float) (color >> 16 & 0xFF) / 255.0f;
        float g = (float) (color >> 8 & 0xFF) / 255.0f;
        float b = (float) (color & 0xFF) / 255.0f;
        this.rCol = r;
        this.gCol = g;
        this.bCol = b;
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleProvider<ParticleOptions> {
        final SpriteSet sprites;

        public Factory(SpriteSet spriteSet) {
            this.sprites = spriteSet;
        }
        @Nullable
        @Override
        public Particle createParticle(ParticleOptions parameters, ClientLevel world, double x, double y, double z, double velocityX, double velocityY, double velocityZ, net.minecraft.util.RandomSource random) {
            return new LeafParticle(world, x, y, z, this.sprites, velocityX, velocityY, velocityZ);
        }
    }
}
