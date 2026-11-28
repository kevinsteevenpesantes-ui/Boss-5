package com.example.bossmod.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;

public class ConsumedZombieEntity extends ZombieEntity {
    private static final TrackedData<Boolean> PURPLE_VARIANT = DataTracker.registerData(
            ConsumedZombieEntity.class,
            TrackedDataHandlerRegistry.BOOLEAN
    );

    public ConsumedZombieEntity(EntityType<? extends ZombieEntity> entityType, World world) {
        super(entityType, world);
        if (!world.isClient && this.random.nextFloat() < 0.35F) {
            this.dataTracker.set(PURPLE_VARIANT, true);
        }
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(PURPLE_VARIANT, false);
    }

    public boolean isPurpleVariant() {
        return this.dataTracker.get(PURPLE_VARIANT);
    }

    public void setPurpleVariant(boolean purpleVariant) {
        this.dataTracker.set(PURPLE_VARIANT, purpleVariant);
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putBoolean("PurpleVariant", this.isPurpleVariant());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        this.setPurpleVariant(nbt.getBoolean("PurpleVariant"));
    }

    @Override
    public boolean tryAttack(ServerWorld world, Entity target) {
        boolean hit = super.tryAttack(world, target);
        if (hit && target instanceof LivingEntity living) {
            if (this.isPurpleVariant()) {
                living.addStatusEffect(new StatusEffectInstance(StatusEffects.WITHER, 120, 1));
                living.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 120, 0));
                world.createExplosion(this, this.getX(), this.getY(), this.getZ(), 2.2F, World.ExplosionSourceType.MOB);
            } else {
                living.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 100, 1));
            }
        }
        return hit;
    }

    @Override
    public ItemStack getPickBlockStack() {
        return new ItemStack(ModItems.CONSUMED_ZOMBIE_SPAWN_EGG);
    }
}
