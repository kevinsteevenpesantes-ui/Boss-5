package com.example.bossmod.entity;

import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.SpiderEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class CobblestoneSpiderEntity extends SpiderEntity {
    private int webCooldown = 0;

    public CobblestoneSpiderEntity(EntityType<? extends SpiderEntity> entityType, World world) {
        super(entityType, world);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.webCooldown > 0) {
            this.webCooldown--;
        }
        if (!this.getWorld().isClient && this.webCooldown == 0 && this.getTarget() != null && this.squaredDistanceTo(this.getTarget()) < 64.0) {
            BlockPos targetPos = this.getTarget().getBlockPos();
            if (this.getWorld().getBlockState(targetPos).isAir()) {
                this.getWorld().setBlockState(targetPos, Blocks.COBWEB.getDefaultState());
                this.webCooldown = 100;
            }
        }
    }

    @Override
    public boolean tryAttack(ServerWorld world, Entity target) {
        boolean hit = super.tryAttack(world, target);
        if (hit && target instanceof LivingEntity living) {
            living.setOnFireFor(4);
            living.addStatusEffect(new StatusEffectInstance(StatusEffects.WITHER, 100, 1));
        }
        return hit;
    }

    @Override
    public ItemStack getPickBlockStack() {
        return new ItemStack(ModItems.COBBLESTONE_SPIDER_SPAWN_EGG);
    }
}
