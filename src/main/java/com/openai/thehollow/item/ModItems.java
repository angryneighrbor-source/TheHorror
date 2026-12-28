package com.openai.thehollow.item;

import com.openai.thehollow.TheHollow;
import java.util.Arrays;
import java.util.List;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

public final class ModItems {
    public static final Item RAW_VOID = item("raw_void", CreativeTabs.MATERIALS);
    public static final Item VOID_INGOT = item("void_ingot", CreativeTabs.MATERIALS);
    public static final Item ECHO_CRYSTAL = item("echo_crystal", CreativeTabs.MATERIALS);
    public static final Item RITUAL_CORE = item("ritual_core", CreativeTabs.MATERIALS);
    public static final Item SEAL_TABLET = item("seal_tablet", CreativeTabs.MISC);
    public static final List<Item> ALL = Arrays.asList(RAW_VOID, VOID_INGOT, ECHO_CRYSTAL, RITUAL_CORE, SEAL_TABLET);

    private ModItems() { }

    private static Item item(String name, CreativeTabs tab) {
        return new Item().setRegistryName(TheHollow.MODID, name)
                .setUnlocalizedName(TheHollow.MODID + "." + name).setCreativeTab(tab);
    }

    public static void register() {
        for (Item item : ALL) ForgeRegistries.ITEMS.register(item);
    }
}
