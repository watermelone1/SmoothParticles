package net.fatcactis.test;

import net.fabricmc.api.ClientModInitializer;
import net.fatcactis.SmoothParticles;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class LateBlocks implements ClientModInitializer {
    public static Block OAK_LOG;
    public static Block LATE_BLOCK;

    @Override
    public void onInitializeClient() {
        if (SmoothParticles.PARTICLE_TYPES.isEmpty()) {
            throw new AssertionError("Late block fixtures must register after Smooth Particles common initialization");
        }
        OAK_LOG = register("oak_log");
        LATE_BLOCK = register("late_block");
    }

    private static Block register(String path) {
        Identifier id = Identifier.fromNamespaceAndPath("smoothparticles-test", path);
        return Registry.register(BuiltInRegistries.BLOCK, id,
            new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, id))));
    }
}
