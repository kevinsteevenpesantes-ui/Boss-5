package com.example.bossmod.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.WardenEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class MiniBossOscuroEntity extends WardenEntity {
    private int sonicCooldown = 0;
    private int roarCooldown = 0;

    public MiniBossOscuroEntity(EntityType<? extends WardenEntity> entityType, World world) {
        super(entityType, world);
    }

    @Override
    protected void mobTick(ServerWorld world) {
        super.mobTick(world);

        if (this.sonicCooldown > 0) {
            this.sonicCooldown--;
        }
        if (this.roarCooldown > 0) {
            this.roarCooldown--;
        }

        LivingEntity target = this.getTarget();
        if (target != null && target.isAlive() && this.canSee(target)) {
            if (this.roarCooldown == 0) {
                this.playSound(SoundEvents.ENTITY_WARDEN_ROAR, 2.0F, 0.85F);
                target.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 140, 0));
                this.roarCooldown = 160;
            }

            if (this.sonicCooldown == 0 && this.squaredDistanceTo(target) < 225.0) {
                performSonicBoom(world, target);
                this.sonicCooldown = 70;
            }
        }
    }

    private void performSonicBoom(ServerWorld world, LivingEntity target) {
        this.playSound(SoundEvents.ENTITY_WARDEN_SONIC_BOOM, 3.0F, 1.0F);
        Vec3d start = this.getEyePos();
        Vec3d end = target.getEyePos();
        Vec3d delta = end.subtract(start);
        if (delta.lengthSquared() < 1.0E-4) {
            return;
        }

        Vec3d dir = delta.normalize();
        int steps = (int) Math.ceil(delta.length() * 4.0);

        for (int i = 1; i <= steps; i++) {
            Vec3d p = start.add(dir.multiply(i * 0.25));
            world.spawnParticles(ParticleTypes.SONIC_BOOM, p.x, p.y, p.z, 1, 0.0, 0.0, 0.0, 0.0);
        }

        target.damage(world, this.getDamageSources().sonicBoom(this), 14.0F);
        double knockback = 1.4;
        target.addVelocity(dir.x * knockback, 0.45, dir.z * knockback);
        target.velocityModified = true;
    }

    @Override
    public boolean tryAttack(ServerWorld world, Entity target) {
        boolean hit = super.tryAttack(world, target);
        if (hit && target instanceof LivingEntity living) {
            living.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 120, 0));
        }
        return hit;
    }

    @Override
    public ItemStack getPickBlockStack() {
        return new ItemStack(ModItems.MINI_BOSS_OSCURO_SPAWN_EGG);
    }
}
