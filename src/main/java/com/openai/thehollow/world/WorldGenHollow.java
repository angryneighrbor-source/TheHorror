package com.openai.thehollow.world;

import com.openai.thehollow.block.ModBlocks;
import java.util.Random;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraft.world.gen.feature.WorldGenMinable;
import net.minecraftforge.fml.common.IWorldGenerator;

public class WorldGenHollow implements IWorldGenerator {
    private final WorldGenMinable voidVein = new WorldGenMinable(ModBlocks.VOID_ORE.getDefaultState(), 5);
    private final WorldGenMinable echoVein = new WorldGenMinable(ModBlocks.ECHO_ORE.getDefaultState(), 3);

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world,
                         IChunkGenerator chunkGenerator, IChunkProvider chunkProvider) {
        if (world.provider.getDimension() != 0) return;
        for (int i = 0; i < 7; i++) {
            int x = chunkX * 16 + random.nextInt(16);
            int y = 5 + random.nextInt(22); // Y 5-26: the first required material is genuinely deep.
            int z = chunkZ * 16 + random.nextInt(16);
            voidVein.generate(world, random, new BlockPos(x, y, z));
        }
        for (int i = 0; i < 2; i++) {
            int x = chunkX * 16 + random.nextInt(16);
            int y = 4 + random.nextInt(9); // Rare echo crystal ore below Y 13.
            int z = chunkZ * 16 + random.nextInt(16);
            echoVein.generate(world, random, new BlockPos(x, y, z));
        }
    }
}
