package com.openai.thehollow.block;

import com.openai.thehollow.TheHollow;
import com.openai.thehollow.item.ModItems;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;

public class BlockHollowOre extends Block {
    private final boolean echo;

    public BlockHollowOre(String name, boolean echo) {
        super(Material.ROCK);
        this.echo = echo;
        setRegistryName(TheHollow.MODID, name);
        setUnlocalizedName(TheHollow.MODID + "." + name);
        setHardness(4.0F);
        setResistance(8.0F);
        setHarvestLevel("pickaxe", 2);
        setLightLevel(echo ? 0.18F : 0.04F);
        setCreativeTab(net.minecraft.creativetab.CreativeTabs.BUILDING_BLOCKS);
    }

    @Override
    public Item getItemDropped(IBlockState state, Random rand, int fortune) {
        return echo ? ModItems.ECHO_CRYSTAL : ModItems.RAW_VOID;
    }

    @Override
    public int quantityDropped(Random random) {
        return echo ? 1 : 1 + random.nextInt(2);
    }

    @Override
    public int quantityDroppedWithBonus(int fortune, Random random) {
        return Math.min(4, quantityDropped(random) + (fortune > 0 ? random.nextInt(fortune + 1) : 0));
    }

    @Override
    public int getExpDrop(IBlockState state, IBlockAccess world, BlockPos pos, int fortune) {
        return echo ? 2 + RANDOM.nextInt(4) : 0;
    }
}
