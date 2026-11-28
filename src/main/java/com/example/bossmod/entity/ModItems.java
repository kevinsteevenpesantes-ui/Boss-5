package com.example.bossmod.entity;

import com.example.bossmod.BossMod;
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
    public static final Item SOMBRA_VORAZ_SPAWN_EGG = registerSpawnEgg(
            "sombra_voraz_spawn_egg", ModEntities.SOMBRA_VORAZ);
    public static final Item CONSUMED_SKELETON_SPAWN_EGG = registerSpawnEgg(
            "consumed_skeleton_spawn_egg", ModEntities.CONSUMED_SKELETON);
    public static final Item DARK_SKELETON_SPAWN_EGG = registerSpawnEgg(
            "dark_skeleton_spawn_egg", ModEntities.DARK_SKELETON);
    public static final Item GHOST_SKELETON_SPAWN_EGG = registerSpawnEgg(
            "ghost_skeleton_spawn_egg", ModEntities.GHOST_SKELETON);

    private ModItems() {
    }

    private static Item registerSpawnEgg(String name, EntityType<? extends MobEntity> entityType) {
        Identifier id = Identifier.of(BossMod.MOD_ID, name);
        RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, id);
        Item item = new SpawnEggItem(entityType, new Item.Settings().registryKey(key));
        return Registry.register(Registries.ITEM, key, item);
    }

    public static void registerItems() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.SPAWN_EGGS).register(entries -> {
            entries.add(SOMBRA_VORAZ_SPAWN_EGG);
            entries.add(CONSUMED_SKELETON_SPAWN_EGG);
            entries.add(DARK_SKELETON_SPAWN_EGG);
            entries.add(GHOST_SKELETON_SPAWN_EGG);
        });
    }
}
