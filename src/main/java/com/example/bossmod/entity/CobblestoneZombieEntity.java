package com.example.bossmod.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class CobblestoneZombieEntity extends ZombieEntity {
    public CobblestoneZombieEntity(EntityType<? extends ZombieEntity> entityType, World world) {
        super(entityType, world);
    }

    @Override
    public void onPlayerCollision(PlayerEntity player) {
        super.onPlayerCollision(player);
        if (!this.getWorld().isClient && this.canSee(player)) {
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.MINING_FATIGUE, 100, 1));
        }
    }

    @Override
    public ItemStack getPickBlockStack() {
        return new ItemStack(ModItems.COBBLESTONE_ZOMBIE_SPAWN_EGG);
    }
}
