package com.example.bossmod;

import com.example.bossmod.entity.ModEntities;
import com.example.bossmod.network.ModRouletteNetworking;
import net.fabricmc.api.ModInitializer;
import net.minecraft.entity.attribute.FabricDefaultAttributeRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BossMod implements ModInitializer {

    public static final String MOD_ID = "bossmod";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ModEntities.registerEntities();
        FabricDefaultAttributeRegistry.register(ModEntities.COBBLESTONE_SPIDER, ModEntities.createSpiderAttributes());
        FabricDefaultAttributeRegistry.register(ModEntities.MINI_BOSS_OSCURO, ModEntities.createMiniBossAttributes());

        ModRouletteNetworking.registerCommonPayloads();
        ModRouletteNetworking.registerServerReceivers();
    }
}
