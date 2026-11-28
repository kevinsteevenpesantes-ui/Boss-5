package com.example.bossmod.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;

public abstract class ModMinionSkeletonEntity extends HostileEntity {

    public static final double ATTACK_DAMAGE_10_HEARTS = 20.0;
    public static final double BASE_SPEED = 0.45;
    public static final double PLAYER_CHASE_MULTIPLIER = 1.95;

    protected ModMinionSkeletonEntity(EntityType<? extends HostileEntity> entityType, World world) {
        super(entityType, world);
        this.experiencePoints = 15;
    }

    public static DefaultAttributeContainer.Builder createMinionAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.MAX_HEALTH, 40.0)
                .add(EntityAttributes.ATTACK_DAMAGE, ATTACK_DAMAGE_10_HEARTS)
                .add(EntityAttributes.MOVEMENT_SPEED, BASE_SPEED)
                .add(EntityAttributes.FOLLOW_RANGE, 160.0);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(1, new FastPlayerMeleeGoal(this, PLAYER_CHASE_MULTIPLIER, true));
        this.goalSelector.add(2, new LookAtEntityGoal(this, PlayerEntity.class, 80.0f));
        this.goalSelector.add(3, new LookAroundGoal(this));

        this.targetSelector.add(1, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    public void setTarget(LivingEntity target) {
        if (target == null || target instanceof PlayerEntity) {
            super.setTarget(target);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.getWorld().isClient) {
            LivingEntity target = this.getTarget();
            if (!(target instanceof PlayerEntity) || !target.isAlive()) {
                if (target != null) {
                    super.setTarget(null);
                }
                return;
            }

            if (this.getNavigation().isIdle()) {
                this.getNavigation().startMovingTo(target, PLAYER_CHASE_MULTIPLIER);
            } else {
                this.getNavigation().setSpeed(PLAYER_CHASE_MULTIPLIER);
            }
        }
    }

    @Override
    public boolean tryAttack(ServerWorld world, Entity target) {
        if (!(target instanceof PlayerEntity player)) {
            return false;
        }
        DamageSource source = this.getDamageSources().mobAttack(this);
        boolean damaged = player.damage(world, source, (float) ATTACK_DAMAGE_10_HEARTS);
        if (damaged) {
            this.onAttacking(player);
        }
        return damaged;
    }

    private static class FastPlayerMeleeGoal extends MeleeAttackGoal {
        public FastPlayerMeleeGoal(HostileEntity mob, double speed, boolean pauseWhenMobIdle) {
            super(mob, speed, pauseWhenMobIdle);
        }

        @Override
        public boolean canStart() {
            LivingEntity target = this.mob.getTarget();
            return target instanceof PlayerEntity && super.canStart();
        }

        @Override
        public boolean shouldContinue() {
            LivingEntity target = this.mob.getTarget();
            return target instanceof PlayerEntity && super.shouldContinue();
        }
    }
}
