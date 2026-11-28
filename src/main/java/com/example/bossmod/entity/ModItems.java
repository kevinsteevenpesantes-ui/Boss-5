package com.example.bossmod;

import com.example.bossmod.entity.ModEntities;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

public final class ModItems {
    public static final Item COBBLESTONE_ZOMBIE_SPAWN_EGG = registerSpawnEgg(
            "cobblestone_zombie_spawn_egg", ModEntities.COBBLESTONE_ZOMBIE, 0x5A5A5A, 0x4A7C3F);
    public static final Item CONSUMED_ZOMBIE_SPAWN_EGG = registerSpawnEgg(
            "consumed_zombie_spawn_egg", ModEntities.CONSUMED_ZOMBIE, 0x2E2E2E, 0x7A1C1C);
    public static final Item DARK_COBBLESTONE_ZOMBIE_SPAWN_EGG = registerSpawnEgg(
            "dark_cobblestone_zombie_spawn_egg", ModEntities.DARK_COBBLESTONE_ZOMBIE, 0x1E1E24, 0x6E2B7A);
    public static final Item COBBLESTONE_SPIDER_SPAWN_EGG = registerSpawnEgg(
            "cobblestone_spider_spawn_egg", ModEntities.COBBLESTONE_SPIDER, 0x3B3B3B, 0xB81D13);
    public static final Item MINI_BOSS_OSCURO_SPAWN_EGG = registerSpawnEgg(
            "mini_boss_oscuro_spawn_egg", ModEntities.MINI_BOSS_OSCURO, 0x16161D, 0x9B1C31);

    public static final Item CONSUMED_SKELETON_SPAWN_EGG = registerSpawnEgg(
            "consumed_skeleton_spawn_egg", ModEntities.CONSUMED_SKELETON, 0x4A4A4A, 0x8F2424);
    public static final Item DARK_SKELETON_SPAWN_EGG = registerSpawnEgg(
            "dark_skeleton_spawn_egg", ModEntities.DARK_SKELETON, 0x1B1B22, 0x5C2D91);
    public static final Item GHOST_SKELETON_SPAWN_EGG = registerSpawnEgg(
            "ghost_skeleton_spawn_egg", ModEntities.GHOST_SKELETON, 0x9BB8C4, 0xDFF4FF);
    public static final Item MOD_MINION_SKELETON_SPAWN_EGG = registerSpawnEgg(
            "mod_minion_skeleton_spawn_egg", ModEntities.MOD_MINION_SKELETON, 0x6E6E6E, 0xC8C8C8);
    public static final Item SOMBRA_VORAZ_SPAWN_EGG = registerSpawnEgg(
            "sombra_voraz_spawn_egg", ModEntities.SOMBRA_VORAZ, 0x0D0D12, 0xD91E2A);

    private ModItems() {
    }

    private static Item registerSpawnEgg(
            String name,
            EntityType<? extends MobEntity> entityType,
            int primaryColor,
            int secondaryColor) {
        Identifier id = Identifier.of(BossMod.MOD_ID, name);
        RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, id);
        Item item = new SpawnEggItem(entityType, primaryColor, secondaryColor, new Item.Settings().registryKey(key));
        return Registry.register(Registries.ITEM, key, item);
    }

    public static void registerItems() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.SPAWN_EGGS).register(entries -> {
            entries.add(COBBLESTONE_ZOMBIE_SPAWN_EGG);
            entries.add(CONSUMED_ZOMBIE_SPAWN_EGG);
            entries.add(DARK_COBBLESTONE_ZOMBIE_SPAWN_EGG);
            entries.add(COBBLESTONE_SPIDER_SPAWN_EGG);
            entries.add(MINI_BOSS_OSCURO_SPAWN_EGG);
            entries.add(CONSUMED_SKELETON_SPAWN_EGG);
            entries.add(DARK_SKELETON_SPAWN_EGG);
            entries.add(GHOST_SKELETON_SPAWN_EGG);
            entries.add(MOD_MINION_SKELETON_SPAWN_EGG);
            entries.add(SOMBRA_VORAZ_SPAWN_EGG);
        });
    }
}
