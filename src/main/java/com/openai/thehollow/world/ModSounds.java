package com.openai.thehollow.world;

import com.openai.thehollow.TheHollow;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

public final class ModSounds {
    public static final SoundEvent WHISPER = sound("whisper");
    public static final SoundEvent KNOCK = sound("knock");
    public static final SoundEvent SCREAM = sound("scream");
    public static final SoundEvent SEAL = sound("seal");

    private ModSounds() { }

    private static SoundEvent sound(String name) {
        ResourceLocation id = new ResourceLocation(TheHollow.MODID, name);
        return new SoundEvent(id).setRegistryName(id);
    }

    public static void register() {
        ForgeRegistries.SOUND_EVENTS.register(WHISPER);
        ForgeRegistries.SOUND_EVENTS.register(KNOCK);
        ForgeRegistries.SOUND_EVENTS.register(SCREAM);
        ForgeRegistries.SOUND_EVENTS.register(SEAL);
    }
}
