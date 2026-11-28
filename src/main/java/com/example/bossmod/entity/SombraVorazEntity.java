package com.example.bossmod.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.attribute.ClampedEntityAttribute;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeInstance;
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
import net.minecraft.registry.entry.RegistryEntry;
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

    // 1 corazón = 2.0 puntos de vida:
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
    private int attackCooldown = 0;
    private int summonCooldown = 140;
    private boolean phase2Reached = false;
    private boolean phase3Reached = false;

    public SombraVorazEntity(EntityType<? extends HostileEntity> entityType, World world) {
        super(entityType, world);
        this.experiencePoints = 10000;
        unlockMaxHealthAttribute();
        this.setHealth(PHASE_1_MAX_HP);
    }

    private void unlockMaxHealthAttribute() {
        EntityAttributeInstance maxHealthInst = this.getAttributeInstance(EntityAttributes.MAX_HEALTH);
        if (maxHealthInst != null) {
            RegistryEntry<EntityAttribute> entry = maxHealthInst.getAttribute();
            if (entry.value() instanceof ClampedEntityAttribute clamped) {
                try {
                    var field = ClampedEntityAttribute.class.getDeclaredField("maxValue");
                    field.setAccessible(true);
                    field.setDouble(clamped, 100000.0);
                } catch (Exception ignored) {
                }
            }
            maxHealthInst.setBaseValue(PHASE_1_MAX_HP);
        }
    }

    private void setPhaseHealth(float targetMaxHp) {
        unlockMaxHealthAttribute();
        EntityAttributeInstance maxHealthInst = this.getAttributeInstance(EntityAttributes.MAX_HEALTH);
        if (maxHealthInst != null) {
            maxHealthInst.setBaseValue(targetMaxHp);
        }
        this.setHealth(targetMaxHp);
    }

    public static DefaultAttributeContainer.Builder createBossAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.MAX_HEALTH, PHASE_1_MAX_HP)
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

            float heartsRemaining = Math.max(0.0f, this.getHealth() / 2.0f);
            this.bossBar.setPercent(Math.max(0.0f, Math.min(1.0f, this.getHealth() / this.getMaxHealth())));
            this.bossBar.setName(Text.literal(
                    Text.translatable("entity.bossmod.sombra_voraz").getString()
                            + " [Fase " + getPhase() + " - " + (int) heartsRemaining + " corazones]"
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
        if (!phase2Reached && getPhase() == 1 && this.getHealth() - amount <= 1.0f) {
            enterPhase2();
            return false;
        }
        if (!phase3Reached && getPhase() == 2 && this.getHealth() - amount <= 1.0f) {
            enterPhase3();
            return false;
        }
        return super.damage(world, source, amount);
    }

    private void enterPhase2() {
        phase2Reached = true;
        this.dataTracker.set(PHASE, 2);
        setPhaseHealth(PHASE_2_MAX_HP);
        Objects.requireNonNull(this.getAttributeInstance(EntityAttributes.MOVEMENT_SPEED)).setBaseValue(0.43);
        this.playSound(SoundEvents.ENTITY_WITHER_SPAWN, 2.5f, 0.75f);
    }

    private void enterPhase3() {
        phase3Reached = true;
        this.dataTracker.set(PHASE, 3);
        setPhaseHealth(PHASE_3_MAX_HP);
        Objects.requireNonNull(this.getAttributeInstance(EntityAttributes.MOVEMENT_SPEED)).setBaseValue(0.49);
        this.playSound(SoundEvents.ENTITY_ENDER_DRAGON_GROWL, 2.5f, 0.65f);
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
        this.playSound(SoundEvents.ENTITY_EVOKER_PREPARE_SUMMON, 2.5f, 0.8f);

        spawnMinionBatch(serverWorld, ModEntities.CONSUMED_SKELETON, MINIONS_PER_SKELETON_TYPE);
        spawnMinionBatch(serverWorld, ModEntities.DARK_SKELETON, MINIONS_PER_SKELETON_TYPE);
        spawnMinionBatch(serverWorld, ModEntities.GHOST_SKELETON, MINIONS_PER_SKELETON_TYPE);

        setExhausted(true);
    }

    private <T extends HostileEntity> void spawnMinionBatch(ServerWorld world, EntityType<T> type, int count) {
        for (int i = 0; i < count; i++) {
            double angle = (2.0 * Math.PI * i) / count + this.random.nextDouble() * 0.3;
            double radius = 5.0 + this.random.nextDouble() * 20.0;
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

        triggerAnim(ANIM_MELEE_CLEAVE, 7);
        this.playSound(SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, 2.5f, 0.85f);

        Box box = this.getBoundingBox().expand(MELEE_RADIUS, 16.0, MELEE_RADIUS);
        List<LivingEntity> targets = serverWorld.getEntitiesByClass(
                LivingEntity.class,
                box,
                e -> e != this && e.isAlive() && !spawnedMinionIds.contains(e.getUuid())
        );

        float baseDamage = (float) this.getAttributeValue(EntityAttributes.ATTACK_DAMAGE);
        float phaseScale = 1.0f + (getPhase() - 1) * 0.25f;
        float finalDamage = baseDamage * phaseScale * DAMAGE_MULTIPLIER;
        DamageSource source = this.getDamageSources().mobAttack(this);

        for (LivingEntity victim : targets) {
            if (this.squaredDistanceTo(victim) <= MELEE_RADIUS * MELEE_RADIUS) {
                victim.damage(serverWorld, source, finalDamage);
                Vec3d knock = victim.getPos().subtract(this.getPos()).normalize().multiply(1.65);
                victim.addVelocity(knock.x, 0.55, knock.z);
                victim.velocityModified = true;
            }
        }

        for (int i = -12; i <= 12; i++) {
            double rad = Math.toRadians(this.getYaw() + i * 7.5);
            double px = this.getX() - Math.sin(rad) * 8.0;
            double pz = this.getZ() + Math.cos(rad) * 8.0;
            serverWorld.spawnParticles(ParticleTypes.SWEEP_ATTACK, px, this.getY() + 4.0, pz, 1, 0, 0, 0, 0);
        }
    }

    public void performRangedBarrage(LivingEntity target) {
        if (!(this.getWorld() instanceof ServerWorld serverWorld) || target == null) return;

        triggerAnim(ANIM_RANGED_VOLLEY, 8);
        this.playSound(SoundEvents.ENTITY_WITHER_SHOOT, 2.5f, 0.9f);

        int count = 3 + getPhase();
        float boltDamage = (float) (this.getAttributeValue(EntityAttributes.ATTACK_DAMAGE) * 0.95f * DAMAGE_MULTIPLIER);

        Vec3d origin = new Vec3d(this.getX(), this.getEyeY() + 1.0, this.getZ());
        Vec3d aim = target.getEyePos().subtract(origin).normalize();

        for (int i = 0; i < count; i++) {
            double offset = (i - (count - 1) / 2.0) * 0.04;
            Vec3d dir = aim.add(offset, offset * 0.25, -offset).normalize();
            ShadowBoltEntity bolt = new ShadowBoltEntity(ModEntities.SHADOW_BOLT, serverWorld, this, boltDamage, RANGED_RADIUS);
            bolt.setPosition(origin);
            bolt.setVelocity(dir.x * 3.1, dir.y * 3.1, dir.z * 3.1);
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
        int loadedPhase = Math.max(1, nbt.getInt("Phase"));
        this.dataTracker.set(PHASE, loadedPhase);
        if (loadedPhase == 3) {
            phase2Reached = true;
            phase3Reached = true;
            setPhaseHealth(PHASE_3_MAX_HP);
        } else if (loadedPhase == 2) {
            phase2Reached = true;
            setPhaseHealth(PHASE_2_MAX_HP);
        } else {
            setPhaseHealth(PHASE_1_MAX_HP);
        }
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
            boss.getLookControl().lookAt(target, 60.0f, 60.0f);

            if (boss.summonCooldown <= 0 && distSq <= RANGED_RADIUS * RANGED_RADIUS) {
                boss.summonSkeletonArmy();
                return;
            }

            if (distSq > MELEE_RADIUS * MELEE_RADIUS) {
                boss.getNavigation().startMovingTo(target, 1.45);
            } else {
                boss.getNavigation().stop();
            }

            int cooldown = Math.max(4, 10 - (boss.getPhase() - 1) * 2);
            if (boss.attackCooldown <= 0) {
                if (distSq <= MELEE_RADIUS * MELEE_RADIUS) {
                    boss.performMeleeSweep(target);
                    boss.attackCooldown = cooldown;
                } else if (distSq <= RANGED_RADIUS * RANGED_RADIUS) {
                    boss.performRangedBarrage(target);
                    boss.attackCooldown = cooldown + 1;
                }
            }
        }
    }
}
```[cite: 11]

---

#### 2. `ConsumedSkeletonEntity.java`, `DarkSkeletonEntity.java` y `GhostSkeletonEntity.java`

```java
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
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class ConsumedSkeletonEntity extends ModMinionSkeletonEntity implements RangedAttackMob {

    // Daño fuerte tipo pillager/vindicator al sacar el hacha de cerca
    public static final float AXE_PILLAGER_DAMAGE = 14.0f;
    private static final double AXE_SWITCH_DISTANCE_SQ = 6.0 * 6.0;

    public ConsumedSkeletonEntity(EntityType<? extends HostileEntity> entityType, World world) {
        super(entityType, world);
        this.equipStack(EquipmentSlot.MAINHAND, new ItemStack(Items.CROSSBOW));
    }

    @Override
    protected void initGoals() {
        super.initGoals();
        this.goalSelector.add(1, new ProjectileAttackGoal(this, 1.4, 16, 32.0f));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient) return;

        LivingEntity target = this.getTarget();
        if (target instanceof PlayerEntity player && player.isAlive()) {
            double distSq = this.squaredDistanceTo(target);
            if (distSq <= AXE_SWITCH_DISTANCE_SQ) {
                if (!this.getMainHandStack().isOf(Items.IRON_AXE)) {
                    this.equipStack(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_AXE));
                }
            } else if (!this.getMainHandStack().isOf(Items.CROSSBOW)) {
                this.equipStack(EquipmentSlot.MAINHAND, new ItemStack(Items.CROSSBOW));
            }
        }
    }

    @Override
    public void shootAt(LivingEntity target, float pullProgress) {
        if (!(this.getWorld() instanceof ServerWorld serverWorld)) return;
        if (this.squaredDistanceTo(target) <= AXE_SWITCH_DISTANCE_SQ) return;

        Vec3d origin = new Vec3d(this.getX(), this.getEyeY() - 0.1, this.getZ());
        Vec3d toTarget = target.getEyePos().subtract(origin);
        double dist = toTarget.length();
        // Trayectoria directa con compensación mínima de gravedad para que la ballesta no falle
        Vec3d aim = toTarget.add(0.0, dist * dist * 0.0012, 0.0).normalize();

        ArrowEntity bolt = new ArrowEntity(serverWorld, this, new ItemStack(Items.ARROW), null);
        bolt.setPosition(origin);
        bolt.setVelocity(aim.x * 3.5, aim.y * 3.5, aim.z * 3.5);
        bolt.setDamage(9.0);
        bolt.addEffect(new StatusEffectInstance(StatusEffects.WITHER, 240, 1));
        serverWorld.spawnEntity(bolt);
    }

    private void applyFastWither(LivingEntity target) {
        // Wither más rápido y duradero (12s = 240 ticks, amplificador 1)
        target.addStatusEffect(new StatusEffectInstance(StatusEffects.WITHER, 240, 1));
    }

    @Override
    public boolean tryAttack(ServerWorld world, Entity target) {
        if (!(target instanceof PlayerEntity player)) {
            return false;
        }
        boolean hit = player.damage(world, world.getDamageSources().mobAttack(this), AXE_PILLAGER_DAMAGE);
        if (hit) {
            applyFastWither(player);
            this.onAttacking(player);
        }
        return hit;
    }
}
```[cite: 5]

```java
package com.example.bossmod.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.RangedAttackMob;
import net.minecraft.entity.ai.goal.ProjectileAttackGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class DarkSkeletonEntity extends ModMinionSkeletonEntity implements RangedAttackMob {

    public DarkSkeletonEntity(EntityType<? extends HostileEntity> entityType, World world) {
        super(entityType, world);
        this.equipStack(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW));
    }

    public static DefaultAttributeContainer.Builder createDarkSkeletonAttributes() {
        return createMinionAttributes()
                .add(EntityAttributes.MOVEMENT_SPEED, 0.62);
    }

    @Override
    protected void initGoals() {
        super.initGoals();
        this.goalSelector.add(1, new ProjectileAttackGoal(this, 1.65, 14, 32.0f));
    }

    @Override
    public void shootAt(LivingEntity target, float pullProgress) {
        if (!(this.getWorld() instanceof ServerWorld serverWorld)) return;

        Vec3d origin = new Vec3d(this.getX(), this.getEyeY() - 0.1, this.getZ());
        Vec3d toTarget = target.getEyePos().subtract(origin);
        double dist = toTarget.length();
        Vec3d aim = toTarget.add(0.0, dist * dist * 0.0018, 0.0).normalize();

        ArrowEntity arrow = new ArrowEntity(serverWorld, this, new ItemStack(Items.ARROW), null);
        arrow.setPosition(origin);
        arrow.setVelocity(aim.x * 3.1, aim.y * 3.1, aim.z * 3.1);
        arrow.setDamage(8.0);
        arrow.addEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 120, 1));
        serverWorld.spawnEntity(arrow);
    }

    @Override
    public boolean tryAttack(ServerWorld world, Entity target) {
        if (!(target instanceof PlayerEntity player)) {
            return false;
        }
        boolean hit = super.tryAttack(world, player);
        if (hit) {
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 120, 1));
        }
        return hit;
    }
}
```[cite: 6]

```java
package com.example.bossmod.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class GhostSkeletonEntity extends ModMinionSkeletonEntity {

    // 2 corazones por golpe = 4.0f de daño; levitación leve de 0.5 segundos = 10 ticks
    public static final float GHOST_SWORD_DAMAGE = 4.0f;
    public static final int LIGHT_LEVITATION_TICKS = 10;

    public GhostSkeletonEntity(EntityType<? extends HostileEntity> entityType, World world) {
        super(entityType, world);
        this.noClip = true;
        this.setNoGravity(true);
        this.equipStack(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
    }

    @Override
    public void tickMovement() {
        this.noClip = true;
        this.setNoGravity(true);
        super.tickMovement();

        PlayerEntity nearestPlayer = this.getWorld().getClosestPlayer(this, 80.0);
        if (nearestPlayer != null && nearestPlayer.isAlive() && !nearestPlayer.isSpectator()) {
            this.setTarget(nearestPlayer);
            Vec3d toPlayer = nearestPlayer.getEyePos().subtract(this.getPos());
            double len = toPlayer.length();
            if (len > 0.05) {
                Vec3d dir = toPlayer.multiply(1.0 / len);
                double speed = 0.45;
                this.setVelocity(dir.x * speed, dir.y * speed, dir.z * speed);
                this.velocityModified = true;
                this.getLookControl().lookAt(nearestPlayer, 60.0f, 60.0f);
            }
        }
    }

    @Override
    public boolean tryAttack(ServerWorld world, Entity target) {
        if (!(target instanceof PlayerEntity player)) {
            return false;
        }
        boolean hit = player.damage(world, world.getDamageSources().mobAttack(this), GHOST_SWORD_DAMAGE);
        if (hit) {
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.LEVITATION, LIGHT_LEVITATION_TICKS, 0, false, false));
            this.onAttacking(player);
        }
        return hit;
    }
}
```[cite: 7]

---

### Cómo aplicarlo sin errores en GitHub

1. Reemplaza el contenido de `SombraVorazEntity.java`, `ConsumedSkeletonEntity.java`, `DarkSkeletonEntity.java` y `GhostSkeletonEntity.java` borrando primero todo el contenido anterior de cada archivo antes de pegar[cite: 5, 6, 7, 11].
2. Haz clic en **Commit changes...** y espera a que termine el build en **Actions**.

¿Al subir estos cuatro archivos ya compila en verde y se reflejan en el juego?
