package com.openai.thehollow;

import com.openai.thehollow.block.ModBlocks;
import com.openai.thehollow.client.CommonProxy;
import com.openai.thehollow.entity.EntityStalker;
import com.openai.thehollow.item.ModItems;
import com.openai.thehollow.world.HorrorEvents;
import com.openai.thehollow.world.ModSounds;
import com.openai.thehollow.world.WorldGenHollow;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.registry.EntityRegistry;
import net.minecraftforge.fml.common.registry.GameRegistry;

@Mod(modid = TheHollow.MODID, name = TheHollow.NAME, version = TheHollow.VERSION,
        acceptedMinecraftVersions = "[1.12.2]")
public class TheHollow {
    public static final String MODID = "thehollow";
    public static final String NAME = "The Hollow";
    public static final String VERSION = "1.0.0";

    @Mod.Instance(MODID)
    public static TheHollow INSTANCE;

    @SidedProxy(clientSide = "com.openai.thehollow.client.ClientProxy",
            serverSide = "com.openai.thehollow.client.CommonProxy")
    public static CommonProxy PROXY;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        ModBlocks.register();
        ModItems.register();
        ModSounds.register();
        GameRegistry.registerWorldGenerator(new WorldGenHollow(), 4);
        EntityRegistry.registerModEntity(new ResourceLocation(MODID, "stalker"),
                EntityStalker.class, "stalker", 1, this, 64, 3, true,
                0x101018, 0x45455A);
        MinecraftForge.EVENT_BUS.register(new HorrorEvents());
        PROXY.preInit();
    }
}
