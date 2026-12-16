package net.fatcactis;

import eu.midnightdust.lib.config.MidnightConfig;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.fatcactis.midnightlib.SmoothParticlesConfig;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.LinkedHashMap;
import java.util.Map;

public class SmoothParticles implements ModInitializer {
    public static final String ID = "smoothparticles";
    public static final Logger LOGGER = LoggerFactory.getLogger(ID);
    public static final Map<Identifier, SimpleParticleType> PARTICLE_TYPES = new LinkedHashMap<>();

    @Override
    public void onInitialize() {
        MidnightConfig.init(ID, SmoothParticlesConfig.class);
        for (Block block : BuiltInRegistries.BLOCK) {
            Identifier blockId = BuiltInRegistries.BLOCK.getKey(block);
            // Bundled definitions use vanilla paths in the smoothparticles namespace.
            if (!blockId.getNamespace().equals("minecraft")) continue;
            SimpleParticleType type = FabricParticleTypes.simple();
            Registry.register(BuiltInRegistries.PARTICLE_TYPE,
                Identifier.fromNamespaceAndPath(ID, blockId.getPath()), type);
            PARTICLE_TYPES.put(blockId, type);
        }
    }

    public static ParticleOptions getParticleFromBlock(Block block) {
        // Resolve at placement time. Blocks registered later need no particle registration.
        SimpleParticleType type = PARTICLE_TYPES.get(BuiltInRegistries.BLOCK.getKey(block));
        return type != null ? type : new BlockParticleOption(ParticleTypes.BLOCK, block.defaultBlockState());
    }
}
