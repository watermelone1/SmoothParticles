package net.fatcactis;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;

public class SmoothParticlesClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        SmoothParticles.PARTICLE_TYPES.forEach(this::register);
    }

    private void register(Identifier blockId, SimpleParticleType type) {
        Block block = BuiltInRegistries.BLOCK.getValue(blockId);
        if (SmoothParticlesClient.class.getResource("/assets/smoothparticles/particles/" + blockId.getPath() + ".json") == null) {
            ParticleProviderRegistry.getInstance().register(type,
                (options, level, x, y, z, xd, yd, zd, random) -> new net.minecraft.client.particle.TerrainParticle(level, x, y, z, xd, yd, zd, block.defaultBlockState()));
            return;
        }
        ParticleProviderRegistry.getInstance().register(type, GravityBlock.Factory::new);
    }
}
