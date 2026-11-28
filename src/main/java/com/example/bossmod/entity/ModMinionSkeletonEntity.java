package com.example.bossmod.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;

public class ModMinionSkeletonEntity extends HostileEntity {

    public static final float UNARMORED_ATTACK_DAMAGE = 20.0f; // 10 corazones (2 HP por corazón)

    public ModMinionSkeletonEntity(EntityType<? extends HostileEntity> entityType, World world) {
        super(entityType, world);
        this.experiencePoints = 15;
    }

    public static DefaultAttributeContainer.Builder createMinionAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.MAX_HEALTH, 24.0)
                .add(EntityAttributes.MOVEMENT_SPEED, 0.48) // Mucho más rápidos
                .add(EntityAttributes.ATTACK_DAMAGE, UNARMORED_ATTACK_DAMAGE)
                .add(EntityAttributes.FOLLOW_RANGE, 64.0);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(1, new MeleeAttackGoal(this, 1.9, false));
        this.goalSelector.add(2, new LookAtEntityGoal(this, PlayerEntity.class, 64.0f));
        this.goalSelector.add(3, new LookAroundGoal(this));

        // Solo buscan y atacan a jugadores, nunca a otros mobs
        this.targetSelector.add(1, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    public boolean canTarget(LivingEntity target) {
        return target instanceof PlayerEntity && super.canTarget(target);
    }

    @Override
    public boolean tryAttack(ServerWorld world, Entity target) {
        if (!(target instanceof PlayerEntity player)) {
            return false;
        }
        boolean hit = player.damage(world, world.getDamageSources().mobAttack(this), UNARMORED_ATTACK_DAMAGE);
        if (hit) {
            this.onAttacking(player);
        }
        return hit;
    }
}
