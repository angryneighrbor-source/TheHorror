package com.openai.thehollow.entity;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackMelee;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import com.openai.thehollow.world.HorrorWorldData;

public class EntityStalker extends EntityMob {
    public EntityStalker(World world) {
        super(world);
        setSize(0.6F, 2.15F);
        experienceValue = 0;
    }

    @Override
    protected void initEntityAI() {
        tasks.addTask(0, new EntityAISwimming(this));
        tasks.addTask(2, new EntityAIAttackMelee(this, 0.92D, false));
        tasks.addTask(5, new EntityAIWander(this, 0.65D));
        tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 36.0F));
        tasks.addTask(7, new EntityAILookIdle(this));
        targetTasks.addTask(1, new EntityAIHurtByTarget(this, true));
        targetTasks.addTask(2, new EntityAINearestAttackableTarget<EntityPlayer>(this, EntityPlayer.class, true));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(26.0D);
        getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.27D);
        getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(3.0D);
        getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(40.0D);
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (!world.isRemote && !HorrorWorldData.get(world).isActive()) {
            setDead();
            return;
        }
        // The apparition is temporary: it should haunt, not permanently camp the player's base.
        if (!world.isRemote && ticksExisted > 20 * 55) setDead();
    }

    @Override
    protected void dropFewItems(boolean wasRecentlyHit, int lootingModifier) {
        // It leaves no loot. The only permanent answer is the ritual in the journal.
    }

    @Override
    protected boolean canDespawn() {
        return true;
    }
}
