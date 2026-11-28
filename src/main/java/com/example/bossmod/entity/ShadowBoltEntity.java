package com.example.bossmod.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class ShadowBoltEntity extends ProjectileEntity {

    private float damage = 60.0f;
    private double maxRange = SombraVorazEntity.RANGED_RADIUS;
    private Vec3d startPos;
    private int lifeTicks = 0;

    public ShadowBoltEntity(EntityType<? extends ProjectileEntity> entityType, World world) {
        super(entityType, world);
    }

    public ShadowBoltEntity(EntityType<? extends ProjectileEntity> entityType, World world, LivingEntity owner, float damage, double maxRange) {
        super(entityType, world);
        this.setOwner(owner);
        this.damage = damage;
        this.maxRange = maxRange;
        this.startPos = owner.getEyePos();
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
    }

    @Override
    public void tick() {
        super.tick();
        if (this.startPos == null) {
            this.startPos = this.getPos();
        }

        lifeTicks++;
        if (lifeTicks > 240 || this.getPos().squaredDistanceTo(startPos) > maxRange * maxRange) {
            this.discard();
            return;
        }

        HitResult hitResult = ProjectileUtil.getCollision(this, this::canHit);
        if (hitResult.getType() != HitResult.Type.MISS) {
            this.onCollision(hitResult);
            return;
        }

        Vec3d vel = this.getVelocity();
        this.setPosition(this.getX() + vel.x, this.getY() + vel.y, this.getZ() + vel.z);

        if (this.getWorld() instanceof ServerWorld serverWorld) {
            serverWorld.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME, this.getX(), this.getY(), this.getZ(), 2, 0.05, 0.05, 0.05, 0.01);
        }
    }

    @Override
    protected void onEntityHit(EntityHitResult entityHitResult) {
        super.onEntityHit(entityHitResult);
        Entity target = entityHitResult.getEntity();
        Entity owner = this.getOwner();
        if (target == owner) return;

        if (this.getWorld() instanceof ServerWorld serverWorld && target instanceof LivingEntity living) {
            living.damage(serverWorld, this.getDamageSources().mobProjectile(this, owner instanceof LivingEntity le ? le : null), damage);
        }
        this.discard();
    }

    @Override
    protected void onCollision(HitResult hitResult) {
        super.onCollision(hitResult);
        if (hitResult.getType() == HitResult.Type.BLOCK && !this.getWorld().isClient) {
            this.discard();
        }
    }

    @Override
    protected boolean canHit(Entity entity) {
        return super.canHit(entity) && entity != this.getOwner();
    }
}
