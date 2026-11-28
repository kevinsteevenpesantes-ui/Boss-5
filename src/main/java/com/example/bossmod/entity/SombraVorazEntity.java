package com.example.bossmod.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.*;

public class SombraVorazEntity extends HostileEntity {

    public static final int MINIONS_PER_SKELETON_TYPE = 30;
    public static final double MELEE_RADIUS = 50.0;
    public static final double RANGED_RADIUS = 300.0;
    public static final float DAMAGE_MULTIPLIER = 3.0f;

    public static final float PHASE_1_MAX_HP = 3000.0f * 2.0f;
    public static final float PHASE_2_MAX_HP = 7000.0f * 2.0f;
    public static final float PHASE_3_MAX_HP = 18000.0f * 2.0f;

    public static final int ANIM_IDLE = 0;
    public static final int ANIM_WALK = 1;
    public static final int ANIM_MELEE_CLEAVE = 2;
    public static final int ANIM_RANGED_VOLLEY = 3;
    public static final int ANIM_SUMMON = 4;
    public static final int ANIM_EXHAUSTED = 5;

    private static final TrackedData<Integer> PHASE =
            DataTracker.registerData(SombraVorazEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Integer> ANIM_STATE =
            DataTracker.registerData(SombraVorazEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Integer> ANIM_TICKS =
            DataTracker.registerData(SombraVorazEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Boolean> EXHAUSTED =
            DataTracker.registerData(SombraVorazEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

    private final ServerBossBar bossBar = new ServerBossBar(
            Text.translatable("entity.bossmod.sombra_voraz"),
            BossBar.Color.PURPLE,
            BossBar.Style.PROGRESS
    );

    private final List<UUID> spawnedMinionIds = new ArrayList<>();
    private int attackCooldown = 0;
    private int summonCooldown = 140;
    private boolean phase2Reached = false;
    private boolean phase3Reached = false;

    public SombraVorazEntity(EntityType<? extends HostileEntity> entityType, World world) {
        super(entityType, world);
        this.experiencePoints = 5000;
    }

    public static DefaultAttributeContainer.Builder createBossAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.MAX_HEALTH, PHASE_1_MAX_HP)
                .add(EntityAttributes.ATTACK_DAMAGE, 21.0 * DAMAGE_MULTIPLIER)
                .add(EntityAttributes.MOVEMENT_SPEED, 0.36)
                .add(EntityAttributes.FOLLOW_RANGE, RANGED_RADIUS)
                .add(EntityAttributes.KNOCKBACK_RESISTANCE, 0.95)
                .add(EntityAttributes.ARMOR, 18.0);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(PHASE, 1);
        builder.add(ANIM_STATE, ANIM_IDLE);
        builder.add(ANIM_TICKS, 0);
        builder.add(EXHAUSTED, false);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(1, new BossCombatGoal(this));
        this.goalSelector.add(2, new LookAtEntityGoal(this, PlayerEntity.class, (float) RANGED_RADIUS));
        this.goalSelector.add(3, new LookAroundGoal(this));

        this.targetSelector.add(1, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    public int getPhase() {
        return this.dataTracker.get(PHASE);
    }

    public int getAnimState() {
        return this.dataTracker.get(ANIM_STATE);
    }

    public int getAnimTicks() {
        return this.dataTracker.get(ANIM_TICKS);
    }

    public boolean isExhausted() {
        return this.dataTracker.get(EXHAUSTED);
    }

    private void setExhausted(boolean exhausted) {
        this.dataTracker.set(EXHAUSTED, exhausted);
        if (exhausted) {
            this.getNavigation().stop();
            this.setVelocity(0.0, Math.min(0.0, this.getVelocity().y), 0.0);
            triggerAnim(ANIM_EXHAUSTED, 30);
        } else if (getAnimState() == ANIM_EXHAUSTED) {
            triggerAnim(ANIM_IDLE, 0);
        }
    }

    public void triggerAnim(int state, int durationTicks) {
        this.dataTracker.set(ANIM_STATE, state);
        this.dataTracker.set(ANIM_TICKS, durationTicks);
    }

    @Override
    public void onStartedTrackingBy(ServerPlayerEntity player) {
        super.onStartedTrackingBy(player);
        this.bossBar.addPlayer(player);
    }

    @Override
    public void onStoppedTrackingBy(ServerPlayerEntity player) {
        super.onStoppedTrackingBy(player);
        this.bossBar.removePlayer(player);
    }

    @Override
    public void tick() {
        super.tick();

        if (!this.getWorld().isClient) {
            updatePhaseProgression();
            cleanupDeadMinions();

            this.bossBar.setPercent(Math.max(0.0f, Math.min(1.0f, this.getHealth() / this.getMaxHealth())));
            this.bossBar.setName(Text.literal(
                    Text.translatable("entity.bossmod.sombra_voraz").getString() + " [Fase " + getPhase() + "]"
            ));

            if (isExhausted()) {
                this.getNavigation().stop();
                this.setVelocity(0.0, Math.min(0.0, this.getVelocity().y), 0.0);
                if (getAnimTicks() <= 1) {
                    triggerAnim(ANIM_EXHAUSTED, 25);
                }
                if (spawnedMinionIds.isEmpty()) {
                    setExhausted(false);
                    summonCooldown = 220;
                }
            } else {
                if (attackCooldown > 0) attackCooldown--;
                if (summonCooldown > 0) summonCooldown--;
            }

            int ticks = getAnimTicks();
            if (ticks > 0) {
                this.dataTracker.set(ANIM_TICKS, ticks - 1);
            } else if (!isExhausted()) {
                int movingState = this.getVelocity().horizontalLengthSquared() > 0.0015 ? ANIM_WALK : ANIM_IDLE;
                this.dataTracker.set(ANIM_STATE, movingState);
            }
        } else if (isExhausted() && this.age % 3 == 0) {
            this.getWorld().addParticle(
                    ParticleTypes.SMOKE,
                    this.getX() + (this.random.nextDouble() - 0.5) * 3.2,
                    this.getY() + 1.2 + this.random.nextDouble() * 2.5,
                    this.getZ() + (this.random.nextDouble() - 0.5) * 3.2,
                    0.0, 0.03, 0.0
            );
        }
    }

    private void updatePhaseProgression() {
        if (!phase2Reached && this.getHealth() <= this.getMaxHealth() * 0.65f && getPhase() < 2) {
            phase2Reached = true;
            this.dataTracker.set(PHASE, 2);
            Objects.requireNonNull(this.getAttributeInstance(EntityAttributes.MAX_HEALTH)).setBaseValue(PHASE_2_MAX_HP);
            this.setHealth(PHASE_2_MAX_HP);
            Objects.requireNonNull(this.getAttributeInstance(EntityAttributes.MOVEMENT_SPEED)).setBaseValue(0.41);
            this.playSound(SoundEvents.ENTITY_WITHER_SPAWN, 2.5f, 0.75f);
        } else if (!phase3Reached && this.getHealth() <= this.getMaxHealth() * 0.45f && getPhase() < 3) {
            phase3Reached = true;
            this.dataTracker.set(PHASE, 3);
            Objects.requireNonNull(this.getAttributeInstance(EntityAttributes.MAX_HEALTH)).setBaseValue(PHASE_3_MAX_HP);
            this.setHealth(PHASE_3_MAX_HP);
            Objects.requireNonNull(this.getAttributeInstance(EntityAttributes.MOVEMENT_SPEED)).setBaseValue(0.47);
            this.playSound(SoundEvents.ENTITY_ENDER_DRAGON_GROWL, 2.5f, 0.65f);
        }
    }

    private void cleanupDeadMinions() {
        if (!(this.getWorld() instanceof ServerWorld serverWorld)) return;
        spawnedMinionIds.removeIf(uuid -> {
            Entity entity = serverWorld.getEntity(uuid);
            return entity == null || !entity.isAlive() || entity.isRemoved();
        });
    }

    public void summonSkeletonArmy() {
        if (!(this.getWorld() instanceof ServerWorld serverWorld)) return;

        triggerAnim(ANIM_SUMMON, 20);
        this.playSound(SoundEvents.ENTITY_EVOKER_PREPARE_SUMMON, 2.2f, 0.8f);

        spawnMinionBatch(serverWorld, ModEntities.CONSUMED_SKELETON, MINIONS_PER_SKELETON_TYPE);
        spawnMinionBatch(serverWorld, ModEntities.DARK_SKELETON, MINIONS_PER_SKELETON_TYPE);
        spawnMinionBatch(serverWorld, ModEntities.GHOST_SKELETON, MINIONS_PER_SKELETON_TYPE);

        setExhausted(true);
    }

    private <T extends HostileEntity> void spawnMinionBatch(ServerWorld world, EntityType<T> type, int count) {
        for (int i = 0; i < count; i++) {
            double angle = (2.0 * Math.PI * i) / count + this.random.nextDouble() * 0.3;
            double radius = 4.0 + this.random.nextDouble() * 16.0;
            double sx = this.getX() + Math.cos(angle) * radius;
            double sz = this.getZ() + Math.sin(angle) * radius;
            double sy = this.getY();

            T minion = type.create(world, SpawnReason.MOB_SUMMONED);
            if (minion != null) {
                minion.refreshPositionAndAngles(sx, sy, sz, this.random.nextFloat() * 360.0f, 0.0f);
                if (this.getTarget() instanceof PlayerEntity player) {
                    minion.setTarget(player);
                }
                world.spawnEntity(minion);
                spawnedMinionIds.add(minion.getUuid());
            }
        }
    }

    public void performMeleeSweep(LivingEntity target) {
        if (!(this.getWorld() instanceof ServerWorld serverWorld)) return;

        triggerAnim(ANIM_MELEE_CLEAVE, 8);
        this.playSound(SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, 2.2f, 0.9f);

        Box box = this.getBoundingBox().expand(MELEE_RADIUS, 12.0, MELEE_RADIUS);
        List<LivingEntity> targets = serverWorld.getEntitiesByClass(
                LivingEntity.class,
                box,
                e -> e != this && e.isAlive() && !spawnedMinionIds.contains(e.getUuid())
        );

        float baseDamage = (float) this.getAttributeValue(EntityAttributes.ATTACK_DAMAGE);
        float phaseScale = 1.0f + (getPhase() - 1) * 0.25f;
        float finalDamage = baseDamage * phaseScale;
        DamageSource source = this.getDamageSources().mobAttack(this);

        for (LivingEntity victim : targets) {
            if (this.squaredDistanceTo(victim) <= MELEE_RADIUS * MELEE_RADIUS) {
                victim.damage(serverWorld, source, finalDamage);
                Vec3d knock = victim.getPos().subtract(this.getPos()).normalize().multiply(1.45);
                victim.addVelocity(knock.x, 0.45, knock.z);
                victim.velocityModified = true;
            }
        }

        for (int i = -10; i <= 10; i++) {
            double rad = Math.toRadians(this.getYaw() + i * 8.0);
            double px = this.getX() - Math.sin(rad) * 5.0;
            double pz = this.getZ() + Math.cos(rad) * 5.0;
            serverWorld.spawnParticles(ParticleTypes.SWEEP_ATTACK, px, this.getY() + 2.0, pz, 1, 0, 0, 0, 0);
        }
    }

    public void performRangedBarrage(LivingEntity target) {
        if (!(this.getWorld() instanceof ServerWorld serverWorld) || target == null) return;

        triggerAnim(ANIM_RANGED_VOLLEY, 9);
        this.playSound(SoundEvents.ENTITY_WITHER_SHOOT, 2.2f, 0.95f);

        int count = 2 + getPhase();
        float boltDamage = (float) (this.getAttributeValue(EntityAttributes.ATTACK_DAMAGE) * 0.85f);

        Vec3d origin = new Vec3d(this.getX(), this.getEyeY() + 0.8, this.getZ());
        Vec3d aim = target.getEyePos().subtract(origin).normalize();

        for (int i = 0; i < count; i++) {
            double offset = (i - (count - 1) / 2.0) * 0.045;
            Vec3d dir = aim.add(offset, offset * 0.3, -offset).normalize();
            ShadowBoltEntity bolt = new ShadowBoltEntity(ModEntities.SHADOW_BOLT, serverWorld, this, boltDamage, RANGED_RADIUS);
            bolt.setPosition(origin);
            bolt.setVelocity(dir.x * 2.8, dir.y * 2.8, dir.z * 2.8);
            serverWorld.spawnEntity(bolt);
        }
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putInt("Phase", getPhase());
        nbt.putBoolean("Exhausted", isExhausted());
        nbt.putInt("AttackCooldown", attackCooldown);
        nbt.putInt("SummonCooldown", summonCooldown);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        this.dataTracker.set(PHASE, Math.max(1, nbt.getInt("Phase")));
        setExhausted(nbt.getBoolean("Exhausted"));
        this.attackCooldown = nbt.getInt("AttackCooldown");
        this.summonCooldown = nbt.getInt("SummonCooldown");
    }

    private static class BossCombatGoal extends Goal {
        private final SombraVorazEntity boss;

        public BossCombatGoal(SombraVorazEntity boss) {
            this.boss = boss;
            this.setControls(EnumSet.of(Control.MOVE, Control.LOOK));
        }

        @Override
        public boolean canStart() {
            if (boss.isExhausted()) return false;
            LivingEntity target = boss.getTarget();
            return target != null && target.isAlive() && boss.squaredDistanceTo(target) <= RANGED_RADIUS * RANGED_RADIUS;
        }

        @Override
        public void tick() {
            if (boss.isExhausted()) {
                boss.getNavigation().stop();
                return;
            }

            LivingEntity target = boss.getTarget();
            if (target == null || !target.isAlive()) return;

            double distSq = boss.squaredDistanceTo(target);
            boss.getLookControl().lookAt(target, 50.0f, 50.0f);

            if (boss.summonCooldown <= 0 && distSq <= RANGED_RADIUS * RANGED_RADIUS) {
                boss.summonSkeletonArmy();
                return;
            }

            if (distSq > MELEE_RADIUS * MELEE_RADIUS) {
                boss.getNavigation().startMovingTo(target, 1.35);
            } else {
                boss.getNavigation().stop();
            }

            int cooldown = Math.max(6, 14 - (boss.getPhase() - 1) * 3);
            if (boss.attackCooldown <= 0) {
                if (distSq <= MELEE_RADIUS * MELEE_RADIUS) {
                    boss.performMeleeSweep(target);
                    boss.attackCooldown = cooldown;
                } else if (distSq <= RANGED_RADIUS * RANGED_RADIUS) {
                    boss.performRangedBarrage(target);
                    boss.attackCooldown = cooldown + 2;
                }
            }
        }
    }
}
