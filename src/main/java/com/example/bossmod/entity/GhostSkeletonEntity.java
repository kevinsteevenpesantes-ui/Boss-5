package com.example.bossmod.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.world.World;

public class GhostSkeletonEntity extends ModMinionSkeletonEntity {

    public GhostSkeletonEntity(EntityType<? extends HostileEntity> entityType, World world) {
        super(entityType, world);
    }

    @Override
    public void tickMovement() {
        super.tickMovement();
        if (!this.isOnGround() && this.getVelocity().y < 0.0) {
            this.setVelocity(this.getVelocity().multiply(1.0, 0.65, 1.0));
        }
        if (this.getWorld().isClient && this.age % 2 == 0) {
            this.getWorld().addParticle(
                    ParticleTypes.SOUL,
                    this.getX() + (this.random.nextDouble() - 0.5) * 0.6,
                    this.getY() + 0.8 + this.random.nextDouble() * 1.0,
                    this.getZ() + (this.random.nextDouble() - 0.5) * 0.6,
                    0.0, 0.02, 0.0
            );
        }
    }
}
