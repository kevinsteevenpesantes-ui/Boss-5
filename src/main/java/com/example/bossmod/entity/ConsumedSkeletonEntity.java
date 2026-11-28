package com.example.bossmod.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.world.World;

public class ConsumedSkeletonEntity extends ModMinionSkeletonEntity {
    public ConsumedSkeletonEntity(EntityType<? extends HostileEntity> entityType, World world) {
        super(entityType, world);
    }
}
