package com.openai.thehollow.block;

import com.openai.thehollow.TheHollow;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

public final class ModBlocks {
    public static final Block VOID_ORE = new BlockHollowOre("void_ore", false);
    public static final Block ECHO_ORE = new BlockHollowOre("echo_ore", true);
    public static final Block SEAL_PEDESTAL = new BlockSealPedestal();

    private ModBlocks() { }

    public static void register() {
        registerBlock(VOID_ORE);
        registerBlock(ECHO_ORE);
        registerBlock(SEAL_PEDESTAL);
    }

    private static void registerBlock(Block block) {
        ForgeRegistries.BLOCKS.register(block);
        Item item = new ItemBlock(block).setRegistryName(block.getRegistryName());
        ForgeRegistries.ITEMS.register(item);
    }
}
