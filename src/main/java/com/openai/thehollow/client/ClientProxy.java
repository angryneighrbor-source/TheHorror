
package com.openai.thehollow.client;

import com.openai.thehollow.TheHollow;
import com.openai.thehollow.block.ModBlocks;
import com.openai.thehollow.entity.EntityStalker;
import com.openai.thehollow.item.ModItems;

import java.util.Arrays;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.entity.RenderBiped;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;

import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class ClientProxy extends CommonProxy {

    @Override
    public void preInit() {
        MinecraftForge.EVENT_BUS.register(this);

        RenderingRegistry.registerEntityRenderingHandler(
            EntityStalker.class,
            RenderStalker::new
        );
    }

    @SubscribeEvent
    public void registerModels(ModelRegistryEvent event) {

        for (Item item : ModItems.ALL) {
            ModelLoader.setCustomModelResourceLocation(
                item,
                0,
                new ModelResourceLocation(
                    item.getRegistryName(),
                    "inventory"
                )
            );
        }

        for (Item item : Arrays.asList(
            Item.getItemFromBlock(ModBlocks.VOID_ORE),
            Item.getItemFromBlock(ModBlocks.ECHO_ORE),
            Item.getItemFromBlock(ModBlocks.SEAL_PEDESTAL)
        )) {
            ModelLoader.setCustomModelResourceLocation(
                item,
                0,
                new ModelResourceLocation(
                    item.getRegistryName(),
                    "inventory"
                )
            );
        }
    }

    @SubscribeEvent
    public void onFogDensity(EntityViewRenderEvent.FogDensity event) {

        Entity viewer = event.getEntity();

        if (viewer == null || viewer.world == null) {
            return;
        }

        boolean stalkerNearby =
            !viewer.world.getEntitiesWithinAABB(
                EntityStalker.class,
                viewer.getEntityBoundingBox().grow(42.0D)
            ).isEmpty();

        if (stalkerNearby) {
            event.setDensity(0.065F);
            event.setCanceled(true);
        }
    }

    private static class RenderStalker
            extends RenderBiped<EntityStalker> {

        private static final ResourceLocation TEXTURE =
            new ResourceLocation(
                TheHollow.MODID,
                "textures/entity/stalker.png"
            );

        public RenderStalker(RenderManager manager) {
            super(manager, new ModelBiped(0.0F), 0.42F);
        }

        @Override
        protected ResourceLocation getEntityTexture(
                EntityStalker entity) {
            return TEXTURE;
        }
    }
}
