package com.example.bossmod.entity;

import com.example.bossmod.BossMod;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

public class ModEntities {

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

    public static final EntityType<SombraVorazEntity> SOMBRA_VORAZ = Registry.register(
            Registries.ENTITY_TYPE,
            SOMBRA_VORAZ_KEY,
            EntityType.Builder.create(SombraVorazEntity::new, SpawnGroup.MONSTER)
                    .dimensions(6.5f, 20.0f) // ~20 bloques de altura y silueta ancha/robusta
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

    public static void registerEntities() {
        FabricDefaultAttributeRegistry.register(SOMBRA_VORAZ, SombraVorazEntity.createBossAttributes());
        FabricDefaultAttributeRegistry.register(CONSUMED_SKELETON, ModMinionSkeletonEntity.createMinionAttributes());
        FabricDefaultAttributeRegistry.register(DARK_SKELETON, ModMinionSkeletonEntity.createMinionAttributes());
        FabricDefaultAttributeRegistry.register(GHOST_SKELETON, ModMinionSkeletonEntity.createMinionAttributes());
    }
}
