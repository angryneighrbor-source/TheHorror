package com.openai.thehollow.world;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.storage.MapStorage;
import net.minecraft.world.storage.WorldSavedData;

public class HorrorWorldData extends WorldSavedData {
    private static final String DATA_NAME = "thehollow_horror_state";
    private long elapsedTicks;
    private boolean active = true;

    public HorrorWorldData(String name) {
        super(name);
    }

    public static HorrorWorldData get(World world) {
        MapStorage storage = world.getPerWorldStorage();
        HorrorWorldData data = (HorrorWorldData) storage.getOrLoadData(HorrorWorldData.class, DATA_NAME);
        if (data == null) {
            data = new HorrorWorldData(DATA_NAME);
            storage.setData(DATA_NAME, data);
        }
        return data;
    }

    public void advance() {
        if (active) {
            elapsedTicks++;
            if (elapsedTicks % 200L == 0L) markDirty();
        }
    }

    public long getElapsedTicks() {
        return elapsedTicks;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
        markDirty();
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        elapsedTicks = nbt.getLong("elapsedTicks");
        active = !nbt.hasKey("active") || nbt.getBoolean("active");
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        compound.setLong("elapsedTicks", elapsedTicks);
        compound.setBoolean("active", active);
        return compound;
    }
}
