package net.fatcactis.test;

import java.lang.reflect.Field;
import java.util.Queue;
import net.fatcactis.GravityBlock;
import net.fatcactis.midnightlib.SmoothParticlesConfig;
import net.minecraft.client.particle.TerrainParticle;
import eu.midnightdust.lib.config.MidnightConfig;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.particles.SimpleParticleType;
import net.fatcactis.SmoothParticles;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class PlacementClientTest implements FabricClientGameTest {
    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }

    @SuppressWarnings("unchecked")
    private static Queue<Particle> pending(ParticleEngine engine) {
        try {
        Field field = ParticleEngine.class.getDeclaredField("particlesToAdd");
        field.setAccessible(true);
        return (Queue<Particle>) field.get(engine);
        } catch (ReflectiveOperationException e) { throw new AssertionError(e); }
    }

    private static double number(Particle particle, Class<?> owner, String name) {
        try {
            Field field = owner.getDeclaredField(name);
            field.setAccessible(true);
            return ((Number) field.get(particle)).doubleValue();
        } catch (ReflectiveOperationException e) { throw new AssertionError(e); }
    }

    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext sp = context.worldBuilder().create()) {
            sp.getConnection().waitForChunksRender();
            sp.getServer().runCommand("fill -5 99 -5 5 99 5 minecraft:stone");
            sp.getServer().runCommand("fill -5 100 -5 5 105 5 minecraft:air");
            sp.getServer().runCommand("tp @p 0.5 100 3.5 180 20");
            sp.getServer().runCommand("gamemode creative @p");
            context.waitTicks(10);
            context.runOnClient(mc -> {
                SmoothParticlesConfig.breakParticles = false;
                SmoothParticlesConfig.particleMultiplier = 1;
                var vanilla = SmoothParticles.getParticleFromBlock(net.minecraft.world.level.block.Blocks.OAK_LOG);
                check(vanilla == SmoothParticles.PARTICLE_TYPES.get(Identifier.withDefaultNamespace("oak_log")),
                    "Vanilla oak log lost its bundled definition");
                check(vanilla instanceof SimpleParticleType, "Vanilla oak log should use a custom particle");
                for (var block : new net.minecraft.world.level.block.Block[]{LateBlocks.OAK_LOG, LateBlocks.LATE_BLOCK}) {
                    check(BuiltInRegistries.BLOCK.getId(block) >= SmoothParticles.PARTICLE_TYPES.size(),
                        "Fixture must have a raw ID beyond the old particle list");
                    check(!SmoothParticles.PARTICLE_TYPES.containsKey(BuiltInRegistries.BLOCK.getKey(block)),
                        "Third-party block unexpectedly has a bundled definition");
                    var option = SmoothParticles.getParticleFromBlock(block);
                    check(option instanceof net.minecraft.core.particles.BlockParticleOption,
                        "Unknown block reused a vanilla definition: " + BuiltInRegistries.BLOCK.getKey(block));
                    var debris = (net.minecraft.core.particles.BlockParticleOption) option;
                    check(debris.getType() == net.minecraft.core.particles.ParticleTypes.BLOCK,
                        "Fallback must use block debris");
                    check(debris.getState() == block.defaultBlockState(), "Fallback lost the block default state");
                    pending(mc.particleEngine).clear();
                    block.setPlacedBy(mc.level, new BlockPos(0, 100, 0), block.defaultBlockState(), mc.player,
                        net.minecraft.world.item.ItemStack.EMPTY);
                    check(pending(mc.particleEngine).size() == 10, "Late block placement did not spawn 10 particles");
                    check(pending(mc.particleEngine).stream().allMatch(p -> p instanceof TerrainParticle),
                        "Late block placement did not use debris");
                    System.out.println("LOOKUP " + BuiltInRegistries.BLOCK.getKey(block) + " rawId="
                        + BuiltInRegistries.BLOCK.getId(block) + " uses default-state debris; placement passed");
                }
            });
            String[] blocks = {"stone", "oak_planks", "stone_slab", "snow", "wet_sponge", "glass", "white_concrete", "exposed_copper", "oak_leaves", "bookshelf", "cyan_glazed_terracotta"};
            for (boolean debris : new boolean[]{true, false}) {
            context.runOnClient(mc -> { SmoothParticlesConfig.breakParticles = debris; SmoothParticlesConfig.particleMultiplier = 1; });
            for (String block : blocks) {
                sp.getServer().runCommand("setblock 0 100 0 minecraft:air");
                sp.getServer().runCommand("item replace entity @p weapon.mainhand with minecraft:" + block + " 64");
                context.waitTicks(3);
                context.runOnClient(mc -> {
                    var target = BuiltInRegistries.BLOCK.getValue(Identifier.withDefaultNamespace(block));
                    check(mc.player.getMainHandItem().is(target.asItem()), "Held item did not synchronize: " + block);
                    Queue<Particle> queue = pending(mc.particleEngine);
                    queue.clear();
                    var result = mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND,
                        new BlockHitResult(new Vec3(0.5, 100, 0.5), Direction.UP, new BlockPos(0, 99, 0), false));
                    check(result.consumesAction(), "Placement failed: " + block);
                    check(mc.level.getBlockState(new BlockPos(0, 100, 0)).is(target), "Wrong placed block: " + block);
                    check(queue.size() > 0, "No placement particles: " + block + " debris=" + debris);
                    check(queue.stream().allMatch(p -> debris || net.fatcactis.SmoothParticlesClient.class.getResource("/assets/smoothparticles/particles/" + block + ".json") == null ? p instanceof TerrainParticle : p instanceof GravityBlock), "Wrong particle provider: " + block);
                    for (Particle p : queue) {
                        double x = number(p, Particle.class, "x");
                        double y = number(p, Particle.class, "y");
                        double z = number(p, Particle.class, "z");
                        check(x >= 0 && x <= 1 && y >= 100 && y <= 101 && z >= 0 && z <= 1, "Particle spawned away from placement: " + block);
                    }
                    if (block.equals("stone")) check(queue.size() == (10), "Wrong default count: " + queue.size());
                    System.out.println("PLACEMENT debris=" + debris + " " + block + " particles=" + queue.size());
                });
                context.waitTicks(2);
                context.runOnClient(mc -> check(mc.level.getBlockState(new BlockPos(0, 100, 0)).is(BuiltInRegistries.BLOCK.getValue(Identifier.withDefaultNamespace(block))), "Server rejected placement: " + block));
                if (block.equals("stone") || block.equals("oak_planks") || block.equals("snow")) context.takeScreenshot("placement-" + (debris ? "debris-" : "custom-") + block);
                context.waitTicks(30);
            }
            }
            for (float multiplier : new float[]{0.5f, 5f}) {
                sp.getServer().runCommand("setblock 0 100 0 minecraft:air");
                sp.getServer().runCommand("item replace entity @p weapon.mainhand with minecraft:stone 64");
                context.waitTicks(3);
                context.runOnClient(mc -> {
                    SmoothParticlesConfig.breakParticles = true;
                    SmoothParticlesConfig.particleMultiplier = multiplier;
                    check(mc.level.getBlockState(new BlockPos(0,100,0)).isAir(), "Control placement area did not synchronize");
                    pending(mc.particleEngine).clear();
                    mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, new BlockHitResult(new Vec3(0.5,100,0.5), Direction.UP, new BlockPos(0,99,0), false));
                    int count = pending(mc.particleEngine).size();
                    check(count == (multiplier == 0.5f ? 5 : 32), "Wrong multiplier count: " + multiplier + " = " + count);
                    System.out.println("MULTIPLIER " + multiplier + " particles=" + count);
                });
                context.waitTicks(4);
            }
            // A zero multiplier is a vanilla placement control in both modes.
            for (boolean debris : new boolean[]{true, false}) {
                sp.getServer().runCommand("setblock 0 100 0 minecraft:air");
                sp.getServer().runCommand("item replace entity @p weapon.mainhand with minecraft:stone 64");
                context.waitTicks(3);
                context.runOnClient(mc -> {
                    SmoothParticlesConfig.breakParticles = debris;
                    SmoothParticlesConfig.particleMultiplier = 0;
                    check(mc.level.getBlockState(new BlockPos(0,100,0)).isAir(), "Control placement area did not synchronize");
                    pending(mc.particleEngine).clear();
                    mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, new BlockHitResult(new Vec3(0.5,100,0.5), Direction.UP, new BlockPos(0,99,0), false));
                    check(mc.level.getBlockState(new BlockPos(0,100,0)).is(net.minecraft.world.level.block.Blocks.STONE), "Vanilla control failed to place");
                    check(pending(mc.particleEngine).isEmpty(), "Zero multiplier should leave vanilla placement");
                });
                context.waitTicks(4);
            }
            context.runOnClient(mc -> {
                int count = 0;
                for (var type : BuiltInRegistries.PARTICLE_TYPE) {
                    if (BuiltInRegistries.PARTICLE_TYPE.getKey(type).getNamespace().equals("smoothparticles")) {
                        check(type instanceof SimpleParticleType, "Unexpected particle type");
                        check(mc.particleEngine.createParticle((SimpleParticleType) type, 0.5, 100.5, 0.5, 0, 0, 0) != null,
                            "Missing provider for " + BuiltInRegistries.PARTICLE_TYPE.getKey(type));
                        count++;
                    }
                }
                check(count == SmoothParticles.PARTICLE_TYPES.size(), "Particle registration count differs from mapping");
                Particle particle = mc.particleEngine.createParticle(SmoothParticles.getParticleFromBlock(net.minecraft.world.level.block.Blocks.STONE), 0.5, 100.5, 0.5, 0, 0, 0);
                for (int i = 0; i < 12; i++) particle.tick();
                check(Math.abs(number(particle, SingleQuadParticle.class, "alpha") - 0.7696) < 0.001,
                    "Particle fade changed");
                for (int i = 0; i < 14; i++) particle.tick();
                check(!particle.isAlive(), "Particle outlived its 25 tick lifetime");
                System.out.println("PROVIDERS " + count + "; fade and lifetime passed");
            });
            context.runOnClient(mc -> {
                var factory = new eu.midnightdust.core.MidnightLib.ModMenuInit().getProvidedConfigScreenFactories().get(SmoothParticles.ID);
                check(factory != null, "Mod Menu config factory missing");
                mc.gui.setScreen(factory.create(null));
            });
            context.waitTicks(2);
            context.takeScreenshot("config");
            context.runOnClient(mc -> { mc.gui.setScreen(null); SmoothParticlesConfig.breakParticles = true; SmoothParticlesConfig.particleMultiplier = 1; });
        }
    }
}
