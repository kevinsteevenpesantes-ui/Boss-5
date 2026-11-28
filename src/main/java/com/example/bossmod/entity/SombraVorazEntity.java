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

    // 1 corazon = 2.0 puntos de vida:
    // Fase 1 = 3,000 corazones (6,000 HP)
    // Fase 2 = 7,000 corazones (14,000 HP)
    // Fase 3 = 18,000 corazones (36,000 HP)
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
    private float phaseMaxHealth = PHASE_1_MAX_HP;
    private float phaseCurrentHealth = PHASE_1_MAX_HP;
    private int attackCooldown = 0;
    private int summonCooldown = 140;
    private boolean phase2Reached = false;
    private boolean phase3Reached = false;

    public SombraVorazEntity(EntityType<? extends HostileEntity> entityType, World world) {
        super(entityType, world);
        this.experiencePoints = 10000;
        configurePhase(1, PHASE_1_MAX_HP, PHASE_1_MAX_HP);
    }

    private void configurePhase(int phaseNumber, float maxHp, float currentHp) {
        this.dataTracker.set(PHASE, phaseNumber);
        this.phaseMaxHealth = maxHp;
        this.phaseCurrentHealth = Math.max(0.0f, Math.min(maxHp, currentHp));

        // Mantiene la vida interna de la entidad alta y sana dentro del rango base sin disparar muerte accidental
        float entityCap = Math.min(this.getMaxHealth(), 1024.0f);
        if (entityCap > 0.0f) {
            this.setHealth(entityCap);
        }
    }

    public static DefaultAttributeContainer.Builder createBossAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.MAX_HEALTH, 1024.0)
                .add(EntityAttributes.ATTACK_DAMAGE, 21.0 * DAMAGE_MULTIPLIER)
                .add(EntityAttributes.MOVEMENT_SPEED, 0.38)
                .add(EntityAttributes.FOLLOW_RANGE, RANGED_RADIUS)
                .add(EntityAttributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(EntityAttributes.ARMOR, 22.0);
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
            cleanupDeadMinions();

            float safeMax = Math.max(1.0f, this.phaseMaxHealth);
            float heartsRemaining = Math.max(0.0f, this.phaseCurrentHealth / 2.0f);
            this.bossBar.setPercent(Math.max(0.0f, Math.min(1.0f, this.phaseCurrentHealth / safeMax)));
            this.bossBar.setName(Text.literal(
                    Text.translatable("entity.bossmod.sombra_voraz").getString()
                            + " [Fase " + getPhase() + " - " + Math.round(heartsRemaining) + " corazones]"
                            + (isExhausted() ? " - Cansado (" + spawnedMinionIds.size() + " esbirros)" : "")
            ));

            if (isExhausted()) {
                this.getNavigation().stop();
                this.setVelocity(0.0, Math.min(0.0, this.getVelocity().y), 0.0);
                if (getAnimTicks() <= 1) {
                    triggerAnim(ANIM_EXHAUSTED, 25);
                }
                if (spawnedMinionIds.isEmpty()) {
                    setExhausted(false);
                    summonCooldown = 200;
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
        } else if (isExhausted() && this.age % 2 == 0) {
            this.getWorld().addParticle(
                    ParticleTypes.SMOKE,
                    this.getX() + (this.random.nextDouble() - 0.5) * 6.0,
                    this.getY() + 2.0 + this.random.nextDouble() * 8.0,
                    this.getZ() + (this.random.nextDouble() - 0.5) * 6.0,
                    0.0, 0.05, 0.0
            );
        }
    }

    @Override
    public boolean damage(ServerWorld world, DamageSource source, float amount) {
        if (amount <= 0.0f) {
            return false;
        }

        this.phaseCurrentHealth -= amount;
        this.playSound(SoundEvents.ENTITY_PLAYER_HURT, 1.2f, 0.85f);

        if (this.phaseCurrentHealth <= 0.0f) {
            if (!phase2Reached && getPhase() == 1) {
                enterPhase2();
                return true;
            }
            if (!phase3Reached && getPhase() == 2) {
                enterPhase3();
                return true;
            }
            this.phaseCurrentHealth = 0.0f;
            return super.damage(world, source, this.getMaxHealth() + 100.0f);
        }

        float entityCap = Math.min(this.getMaxHealth(), 1024.0f);
        if (entityCap > 1.0f && this.getHealth() <= 2.0f) {
            this.setHealth(entityCap);
        }
        return true;
    }

    private void enterPhase2() {
        phase2Reached = true;
        configurePhase(2, PHASE_2_MAX_HP, PHASE_2_MAX_HP);
        Objects.requireNonNull(this.getAttributeInstance(EntityAttributes.
