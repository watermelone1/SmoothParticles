package net.fatcactis.mixin;

import net.fatcactis.MathUtil;
import net.fatcactis.SmoothParticles;
import net.fatcactis.midnightlib.SmoothParticlesConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.TerrainParticle;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.concurrent.atomic.AtomicInteger;

@Mixin(Block.class)
public class ParticleSpawning {

    @Inject(at = @At("HEAD"), method = "setPlacedBy")
    protected void spawnParticles(Level world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack itemStack, CallbackInfo ci) {
        if (!world.isClientSide() || SmoothParticlesConfig.particleMultiplier <= 0) return;
        if (SmoothParticlesConfig.breakParticles) {
            AtomicInteger counter = new AtomicInteger();

            if (!state.isAir()) {
                VoxelShape voxelShape = state.getShape(world, pos);
                voxelShape.forAllBoxes((minX, minY, minZ, maxX, maxY, maxZ) -> {
                    double d = Math.min(1.0, maxX - minX);
                    double e = Math.min(1.0, maxY - minY);
                    double f = Math.min(1.0, maxZ - minZ);
                    int i = Math.max(2, MathUtil.intCeil(d / (0.25)));
                    int j = Math.max(2, MathUtil.intCeil(e / (0.25)));
                    int k = Math.max(2, MathUtil.intCeil(f / (0.25)));

                    for(int l = 0; l < i; ++l) {
                        for(int m = 0; m < j; ++m) {
                            for(int n = 0; n < k; ++n) {
                                double g = ((double)l + 0.5) / (double)i;
                                double h = ((double)m + 0.5) / (double)j;
                                double o = ((double)n + 0.5) / (double)k;
                                double p = g * d + minX;
                                double q = h * e + minY;
                                double r = o * f + minZ;
                                counter.getAndIncrement();
                                if (counter.get() % Math.max(2, Math.round(7 / SmoothParticlesConfig.particleMultiplier)) == 1) {
                                    Minecraft.getInstance().particleEngine.add(new TerrainParticle(Minecraft.getInstance().level, (double)pos.getX() + p, (double)pos.getY() + q, (double)pos.getZ() + r, g - 0.5, h - 0.5, o - 0.5, state, pos));
                                }
                            }
                        }
                    }

                });
            }
        }
        else {
            spawnBlockParticles(world, pos, state.getBlock(), (int) (10 * SmoothParticlesConfig.particleMultiplier));
        }
    }

    private void spawnBlockParticles(Level world, BlockPos pos, Block block, int num) {
        for (int i = 0; i < num; i++) {
            world.addParticle(SmoothParticles.getParticleFromBlock(block),
                pos.getX() + Math.random(), pos.getY() + Math.random(), pos.getZ() + Math.random(),
                (Math.random() - 0.5) * 0.25d, (Math.random() - 0.5) * 0.25d, (Math.random() - 0.5) * 0.25d);
        }
    }

}
