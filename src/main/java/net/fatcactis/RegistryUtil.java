package net.fatcactis;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;

public class RegistryUtil {
    public static int getIdFromBlock(Block block) {
        return BuiltInRegistries.BLOCK.getId(block);
    }
    public static Block getBlockFromId(int block) { return BuiltInRegistries.BLOCK.byId(block); }
}
