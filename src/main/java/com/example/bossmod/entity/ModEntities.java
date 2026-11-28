package com.example.bossmod.entity;

import com.example.bossmod.BossMod;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.SpiderEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

public final class ModEntities {

    public static final RegistryKey<EntityType<?>> SOMBRA_VORAZ_KEY =
            RegistryKey.of(RegistryKeys.ENTITY_TYPE, Identifier.of(BossMod.MOD_ID, "sombra_voraz"));

    public static final RegistryKey<EntityType<?>> SHADOW_BOLT_KEY =
            RegistryKey.of(RegistryKeys.ENTITY_TYPE, Identifier.of(BossMod.MOD_ID, "shadow_bolt"));

    public static final RegistryKey<EntityType<?>> CONSUMED_SKELETON_KEY =
            RegistryKey.of(RegistryKeys.ENTITY_TYPE, Identifier.of(BossMod.MOD_ID, "consumed_skeleton"));

    public static final RegistryKey<EntityType<?>> DARK_SKELETON_KEY =
            RegistryKey.of(RegistryKeys.ENTITY_TYPE, Identifier.of(BossMod.MOD_ID, "dark_skeleton"));

    public static final RegistryKey<EntityType<?>> GHOST_SKELETON_KEY =
            RegistryKey.of(RegistryKeys.ENTITY_TYPE, Identifier.of(BossMod.MOD_ID, "ghost_skeleton"));

    public static final RegistryKey<EntityType<?>> COBBLESTONE_ZOMBIE_KEY =
            RegistryKey.of(RegistryKeys.ENTITY_TYPE, Identifier.of(BossMod.MOD_ID, "cobblestone_zombie"));

    public static final RegistryKey<EntityType<?>> CONSUMED_ZOMBIE_KEY =
            RegistryKey.of(RegistryKeys.ENTITY_TYPE, Identifier.of(BossMod.MOD_ID, "consumed_zombie"));

    public static final RegistryKey<EntityType<?>> DARK_COBBLESTONE_ZOMBIE_KEY =
            RegistryKey.of(RegistryKeys.ENTITY_TYPE, Identifier.of(BossMod.MOD_ID, "dark_cobblestone_zombie"));

    public static final RegistryKey<EntityType<?>> COBBLESTONE_SPIDER_KEY =
            RegistryKey.of(RegistryKeys.ENTITY_TYPE, Identifier.of(BossMod.MOD_ID, "cobblestone_spider"));

    public static final RegistryKey<EntityType<?>> MINI_BOSS_OSCURO_KEY =
            RegistryKey.of(RegistryKeys.ENTITY_TYPE, Identifier.of(BossMod.MOD_ID, "mini_boss_oscuro"));

    public static final EntityType<SombraVorazEntity> SOMBRA_VORAZ = Registry.register(
            Registries.ENTITY_TYPE,
            SOMBRA_VORAZ_KEY,
            EntityType.Builder.create(SombraVorazEntity::new, SpawnGroup.MONSTER)
                    .dimensions(6.5f, 20.0f)
                    .maxTrackingRange(320)
                    .trackingTickInterval(1)
                    .build(SOMBRA_VORAZ_KEY)
    );

    public static final EntityType<ShadowBoltEntity> SHADOW_BOLT = Registry.register(
            Registries.ENTITY_TYPE,
            SHADOW_BOLT_KEY,
            EntityType.Builder.<ShadowBoltEntity>create(ShadowBoltEntity::new, SpawnGroup.MISC)
                    .dimensions(0.85f, 0.85f)
                    .maxTrackingRange(320)
                    .trackingTickInterval(1)
                    .build(SHADOW_BOLT_KEY)
    );

    public static final EntityType<ConsumedSkeletonEntity> CONSUMED_SKELETON = Registry.register(
            Registries.ENTITY_TYPE,
            CONSUMED_SKELETON_KEY,
            EntityType.Builder.create(ConsumedSkeletonEntity::new, SpawnGroup.MONSTER)
                    .dimensions(0.6f, 1.99f)
                    .maxTrackingRange(160)
                    .build(CONSUMED_SKELETON_KEY)
    );

    public static final EntityType<DarkSkeletonEntity> DARK_SKELETON = Registry.register(
            Registries.ENTITY_TYPE,
            DARK_SKELETON_KEY,
            EntityType.Builder.create(DarkSkeletonEntity::new, SpawnGroup.MONSTER)
                    .dimensions(0.6f, 1.99f)
                    .maxTrackingRange(160)
                    .build(DARK_SKELETON_KEY)
    );

    public static final EntityType<GhostSkeletonEntity> GHOST_SKELETON = Registry.register(
            Registries.ENTITY_TYPE,
            GHOST_SKELETON_KEY,
            EntityType.Builder.create(GhostSkeletonEntity::new, SpawnGroup.MONSTER)
                    .dimensions(0.6f, 1.99f)
                    .maxTrackingRange(160)
                    .build(GHOST_SKELETON_KEY)
    );

    public static final EntityType<CobblestoneZombieEntity> COBBLESTONE_ZOMBIE = Registry.register(
            Registries.ENTITY_TYPE,
            COBBLESTONE_ZOMBIE_KEY,
            EntityType.Builder.create(CobblestoneZombieEntity::new, SpawnGroup.MONSTER)
                    .dimensions(0.6f, 1.95f)
                    .maxTrackingRange(160)
                    .build(COBBLESTONE_ZOMBIE_KEY)
    );

    public static final EntityType<ConsumedZombieEntity> CONSUMED_ZOMBIE = Registry.register(
            Registries.ENTITY_TYPE,
            CONSUMED_ZOMBIE_KEY,
            EntityType.Builder.create(ConsumedZombieEntity::new, SpawnGroup.MONSTER)
                    .dimensions(0.6f, 1.95f)
                    .maxTrackingRange(160)
                    .build(CONSUMED_ZOMBIE_KEY)
    );

    public static final EntityType<DarkCobblestoneZombieEntity> DARK_COBBLESTONE_ZOMBIE = Registry.register(
            Registries.ENTITY_TYPE,
            DARK_COBBLESTONE_ZOMBIE_KEY,
            EntityType.Builder.create(DarkCobblestoneZombieEntity::new, SpawnGroup.MONSTER)
                    .dimensions(0.6f, 1.95f)
                    .maxTrackingRange(160)
                    .build(DARK_COBBLESTONE_ZOMBIE_KEY)
    );

    public static final EntityType<CobblestoneSpiderEntity> COBBLESTONE_SPIDER = Registry.register(
            Registries.ENTITY_TYPE,
            COBBLESTONE_SPIDER_KEY,
            EntityType.Builder.create(CobblestoneSpiderEntity::new, SpawnGroup.MONSTER)
                    .dimensions(1.4f, 0.9f)
                    .maxTrackingRange(160)
                    .build(COBBLESTONE_SPIDER_KEY)
    );

    public static final EntityType<MiniBossOscuroEntity> MINI_BOSS_OSCURO = Registry.register(
            Registries.ENTITY_TYPE,
            MINI_BOSS_OSCURO_KEY,
            EntityType.Builder.create(MiniBossOscuroEntity::new, SpawnGroup.MONSTER)
                    .dimensions(1.2f, 2.8f)
                    .maxTrackingRange(200)
                    .build(MINI_BOSS_OSCURO_KEY)
    );

    private ModEntities() {
    }

    private static DefaultAttributeContainer.Builder defaultZombieLikeAttributes() {
        return ZombieEntity.createZombieAttributes()
                .add(EntityAttributes.MAX_HEALTH, 28.0)
                .add(EntityAttributes.ATTACK_DAMAGE, 4.0);
    }

    private static DefaultAttributeContainer.Builder defaultSpiderLikeAttributes() {
        return SpiderEntity.createSpiderAttributes()
                .add(EntityAttributes.MAX_HEALTH, 24.0)
                .add(EntityAttributes.ATTACK_DAMAGE, 3.5);
    }

    private static DefaultAttributeContainer.Builder defaultMiniBossAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.MAX_HEALTH, 120.0)
                .add(EntityAttributes.MOVEMENT_SPEED, 0.28)
                .add(EntityAttributes.ATTACK_DAMAGE, 8.0)
                .add(EntityAttributes.ARMOR, 6.0)
                .add(EntityAttributes.FOLLOW_RANGE, 32.0);
    }

    public static void registerEntities() {
        FabricDefaultAttributeRegistry.register(SOMBRA_VORAZ, SombraVorazEntity.createBossAttributes());
        FabricDefaultAttributeRegistry.register(CONSUMED_SKELETON, ModMinionSkeletonEntity.createMinionAttributes());
        FabricDefaultAttributeRegistry.register(DARK_SKELETON, ModMinionSkeletonEntity.createMinionAttributes());
        FabricDefaultAttributeRegistry.register(GHOST_SKELETON, ModMinionSkeletonEntity.createMinionAttributes());
        FabricDefaultAttributeRegistry.register(COBBLESTONE_ZOMBIE, defaultZombieLikeAttributes());
        FabricDefaultAttributeRegistry.register(CONSUMED_ZOMBIE, defaultZombieLikeAttributes());
        FabricDefaultAttributeRegistry.register(DARK_COBBLESTONE_ZOMBIE, defaultZombieLikeAttributes());
        FabricDefaultAttributeRegistry.register(COBBLESTONE_SPIDER, defaultSpiderLikeAttributes());
        FabricDefaultAttributeRegistry.register(MINI_BOSS_OSCURO, defaultMiniBossAttributes());
    }
}
