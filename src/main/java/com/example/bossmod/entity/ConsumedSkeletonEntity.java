package com.example.bossmod.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.RangedAttackMob;
import net.minecraft.entity.ai.goal.ProjectileAttackGoal;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class ConsumedSkeletonEntity extends ModMinionSkeletonEntity implements RangedAttackMob {

    // Daño fuerte estilo pillager/saqueador al golpear con el hacha
    public static final float AXE_PILLAGER_DAMAGE = 14.0f;
    private static final double AXE_SWITCH_DISTANCE = 6.0;
    private static final double AXE_SWITCH_DISTANCE_SQ = AXE_SWITCH_DISTANCE * AXE_SWITCH_DISTANCE;
    private static final double AXE_HIT_RANGE_SQ = 3.2 * 3.2;

    // Wither más rápido y duradero (12 segundos = 240 ticks, amplificador 1)
    private static final int WITHER_DURATION_TICKS = 240;
    private static final int WITHER_AMPLIFIER = 1;

    private int axeAttackCooldown = 0;

    public ConsumedSkeletonEntity(EntityType<? extends HostileEntity> entityType, World world) {
        super(entityType, world);
        equipWeapon(new ItemStack(Items.CROSSBOW));
    }

    private void equipWeapon(ItemStack stack) {
        this.setStackInHand(Hand.MAIN_HAND, stack);
        this.equipStack(EquipmentSlot.MAINHAND, stack);
    }

    @Override
    protected void initGoals() {
        super.initGoals();
        this.goalSelector.add(1, new ProjectileAttackGoal(this, 1.35, 16, 32.0f) {
            @Override
            public boolean canStart() {
                LivingEntity target = ConsumedSkeletonEntity.this.getTarget();
                if (target == null || !target.isAlive()) return false;
                if (ConsumedSkeletonEntity.this.squaredDistanceTo(target) <= AXE_SWITCH_DISTANCE_SQ) {
                    return false;
                }
                return super.canStart();
            }

            @Override
            public boolean shouldContinue() {
                LivingEntity target = ConsumedSkeletonEntity.this.getTarget();
                if (target == null || !target.isAlive()) return false;
                if (ConsumedSkeletonEntity.this.squaredDistanceTo(target) <= AXE_SWITCH_DISTANCE_SQ) {
                    return false;
                }
                return super.shouldContinue();
            }
        });
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient) return;

        if (axeAttackCooldown > 0) {
            axeAttackCooldown--;
        }

        LivingEntity target = this.getTarget();
        if (target instanceof PlayerEntity player && player.isAlive() && !player.isSpectator()) {
            double distSq = this.squaredDistanceTo(player);
            if (distSq <= AXE_SWITCH_DISTANCE_SQ) {
                if (!this.getMainHandStack().isOf(Items.IRON_AXE)) {
                    equipWeapon(new ItemStack(Items.IRON_AXE));
                }

                this.getLookControl().lookAt(player, 45.0f, 45.0f);
                this.getNavigation().startMovingTo(player, 1.55);

                if (distSq <= AXE_HIT_RANGE_SQ && axeAttackCooldown <= 0 && this.getWorld() instanceof ServerWorld serverWorld) {
                    this.swingHand(Hand.MAIN_HAND);
                    tryAttack(serverWorld, player);
                    axeAttackCooldown = 18;
                }
            } else {
                if (!this.getMainHandStack().isOf(Items.CROSSBOW)) {
                    equipWeapon(new ItemStack(Items.CROSSBOW));
                }
            }
        } else if (!this.getMainHandStack().isOf(Items.CROSSBOW)) {
            equipWeapon(new ItemStack(Items.CROSSBOW));
        }
    }

    @Override
    public void shootAt(LivingEntity target, float pullProgress) {
        if (!(this.getWorld() instanceof ServerWorld serverWorld)) return;
        if (this.squaredDistanceTo(target) <= AXE_SWITCH_DISTANCE_SQ) return;

        if (!this.getMainHandStack().isOf(Items.CROSSBOW)) {
            equipWeapon(new ItemStack(Items.CROSSBOW));
        }
        this.swingHand(Hand.MAIN_HAND);

        Vec3d origin = new Vec3d(this.getX(), this.getEyeY() - 0.1, this.getZ());
        Vec3d toTarget = target.getEyePos().subtract(origin);
        double dist = toTarget.length();
        Vec3d aim = toTarget.add(0.0, dist * dist * 0.0012, 0.0).normalize();

        ArrowEntity bolt = new ArrowEntity(serverWorld, this, new ItemStack(Items.ARROW), null);
        bolt.setPosition(origin);
        bolt.setVelocity(aim.x * 3.5, aim.y * 3.5, aim.z * 3.5);
        bolt.setDamage(9.0);
        bolt.addEffect(new StatusEffectInstance(StatusEffects.WITHER, WITHER_DURATION_TICKS, WITHER_AMPLIFIER));
        serverWorld.spawnEntity(bolt);
    }

    private void applyFastAndLongWither(LivingEntity target) {
        target.addStatusEffect(new StatusEffectInstance(StatusEffects.WITHER, WITHER_DURATION_TICKS, WITHER_AMPLIFIER));
    }

    @Override
    public boolean tryAttack(ServerWorld world, Entity target) {
        if (!(target instanceof PlayerEntity player)) {
            return false;
        }
        if (!this.getMainHandStack().isOf(Items.IRON_AXE)) {
            equipWeapon(new ItemStack(Items.IRON_AXE));
        }
        this.swingHand(Hand.MAIN_HAND);

        boolean hit = player.damage(world, world.getDamageSources().mobAttack(this), AXE_PILLAGER_DAMAGE);
        if (hit) {
            applyFastAndLongWither(player);
            this.onAttacking(player);
        }
        return hit;
    }
}
